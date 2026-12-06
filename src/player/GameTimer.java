package player;

/**
 * A simple one-second countdown timer for EcoQuest.
 *
 * <p>The timer owns one daemon worker thread. That worker waits for timer
 * state changes and runs every listener callback, so callbacks never overlap.
 * All shared timer state is protected by a short-lived private state lock.
 * Listener code always runs outside that lock.</p>
 *
 * <p>Lifecycle methods ({@link #start()}, {@link #stop()}, and
 * {@link #reset()}) never wait for listener code. Therefore a callback that
 * was already claimed may still finish after a lifecycle method returns.
 * Callbacks that have not been claimed yet are cancelled when a newer timer
 * run replaces their run; every run has its own generation number.</p>
 *
 * <p>If {@link #stop()} finds that the deadline has already passed, it marks
 * the final expiry as pending and wakes the worker. The worker then delivers
 * {@link Listener#onExpired()} once, after any callback that is already
 * running has returned.</p>
 *
 * <p>Typical use:</p>
 *
 * <pre>
 * GameTimer timer = new GameTimer(30, new GameTimer.Listener() {
 *     public void onTick(int secondsRemaining) {
 *         timeLabel.setText("Time: " + secondsRemaining);
 *     }
 *
 *     public void onExpired() {
 *         // Called exactly once when the countdown reaches zero.
 *     }
 * });
 * timer.start();
 * </pre>
 */
public final class GameTimer {

    /**
     * Receives timer updates. Timer callbacks normally run on the timer's
     * worker thread, not on the Swing event thread, so UI code should use
     * {@code SwingUtilities.invokeLater(...)} when necessary.
     */
    public interface Listener {

        /**
         * Called when the displayed number of remaining seconds changes.
         *
         * @param secondsRemaining whole seconds still remaining
         */
        void onTick(int secondsRemaining);

        /**
         * Called exactly once when the countdown reaches zero.
         */
        void onExpired();
    }

    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long NANOS_PER_MILLISECOND = 1_000_000L;
    private static final String WORKER_NAME = "ecoquest-game-timer";

    private final Object stateLock = new Object();
    private final int totalSeconds;
    private final Listener listener;

    private int remainingSeconds;
    private long deadlineNanos;
    private long generation;
    private boolean running;
    private boolean expired;
    private boolean expiryDelivered;
    private Thread worker;

    /**
     * Creates a timer with the supplied duration.
     *
     * @param totalSeconds the starting number of seconds; must be positive
     * @param listener     the listener that receives timer events
     */
    public GameTimer(int totalSeconds, Listener listener) {
        if (totalSeconds <= 0) {
            throw new IllegalArgumentException("Timer duration must be positive.");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Timer listener cannot be null.");
        }

        this.totalSeconds = totalSeconds;
        this.listener = listener;
        this.remainingSeconds = totalSeconds;
        this.deadlineNanos = 0L;
        this.generation = 0L;
        this.running = false;
        this.expired = false;
        this.expiryDelivered = false;
        this.worker = null;
    }

    /**
     * Starts the countdown, or resumes it after {@link #stop()}.
     *
     * <p>If the timer already expired, a fresh countdown starts from the
     * original duration. Calling this method while the timer is already
     * running has no effect. This method does not wait for listener code, so
     * an already-claimed callback may still finish after it returns.</p>
     */
    public void start() {
        Thread threadToStart = null;

        synchronized (stateLock) {
            if (running) {
                return;
            }

            // A timer owns exactly one worker thread. Create it on the first
            // start and reuse it for every later run.
            if (worker == null) {
                Thread newWorker = new Thread(this::runWorker, WORKER_NAME);
                newWorker.setDaemon(true);
                worker = newWorker;
                threadToStart = newWorker;
            }

            // A stopped timer resumes from its remaining time. An expired
            // timer starts a new countdown from the original duration.
            if (expired || remainingSeconds <= 0) {
                remainingSeconds = totalSeconds;
                expired = false;
                expiryDelivered = false;
            }

            // A new generation cancels callbacks that have not been claimed
            // for this run yet.
            generation++;
            deadlineNanos = System.nanoTime()
                    + (remainingSeconds * NANOS_PER_SECOND);
            running = true;

            // Wake the worker so it can begin counting immediately.
            stateLock.notifyAll();
        }

        // Start the worker outside the state lock. Thread startup is quick and
        // must never wait for listener code.
        if (threadToStart != null) {
            threadToStart.start();
        }
    }

    /**
     * Stops the countdown and preserves the current remaining time.
     *
     * <p>The method is idempotent. If the timer has already reached zero, the
     * expiry callback is delivered once by the worker if it has not already
     * been delivered. This method does not wait for listener code, so an
     * already-claimed callback may still finish after it returns.</p>
     */
    public void stop() {
        synchronized (stateLock) {
            if (running) {
                long remainingNanos = deadlineNanos - System.nanoTime();

                if (remainingNanos <= 0L) {
                    // The deadline passed while the worker was busy. Leave
                    // expiryDelivered false so the worker can claim and deliver
                    // the final expiry on the timer worker thread.
                    remainingSeconds = 0;
                    running = false;
                    expired = true;
                } else {
                    remainingSeconds = toSecondsRoundedUp(remainingNanos);
                    running = false;
                    generation++;
                }

                deadlineNanos = 0L;
            }

            // If the timer is already stopped with a pending expiry, leave the
            // pending state alone. The worker will deliver it.
            stateLock.notifyAll();
        }
    }

    /**
     * Stops the timer and resets it to the original duration.
     *
     * <p>The timer remains stopped after this call. No expiry callback is
     * fired while resetting. This method does not wait for listener code, so
     * an already-claimed callback may still finish after it returns.</p>
     */
    public void reset() {
        synchronized (stateLock) {
            generation++;
            running = false;
            expired = false;
            expiryDelivered = false;
            remainingSeconds = totalSeconds;
            deadlineNanos = 0L;

            stateLock.notifyAll();
        }
    }

    /**
     * Returns the current number of whole seconds remaining.
     *
     * @return remaining seconds, or 0 after expiry
     */
    public int getRemainingSeconds() {
        synchronized (stateLock) {
            if (running) {
                long remainingNanos = deadlineNanos - System.nanoTime();
                if (remainingNanos <= 0L) {
                    return 0;
                }
                return toSecondsRoundedUp(remainingNanos);
            }
            return remainingSeconds;
        }
    }

    public boolean isRunning() {
        synchronized (stateLock) {
            return running;
        }
    }

    public boolean isExpired() {
        synchronized (stateLock) {
            return expired;
        }
    }

    /**
     * The single worker loop. It waits for timer state changes, calculates the
     * remaining time from the nano-time deadline, and runs every callback.
     * Only this thread invokes the listener, so callbacks are serialized.
     */
    private void runWorker() {
        int lastReportedSecond = -1;
        long lastTickGeneration = -1L;

        while (true) {
            int tickValue = -1;
            boolean expireNow = false;
            long runGeneration;

            synchronized (stateLock) {
                // Wait while there is neither a countdown nor a pending
                // expiry. The wait releases the lock, so lifecycle methods can
                // still update the state and notify us.
                while (!running && !(expired && !expiryDelivered)) {
                    waitForStateChange();
                }

                runGeneration = generation;

                if (expired && !expiryDelivered) {
                    // The expiry will be claimed just before it is delivered,
                    // so a newer run can still cancel it first.
                    expireNow = true;
                } else {
                    long remainingNanos = deadlineNanos - System.nanoTime();

                    if (remainingNanos <= 0L) {
                        remainingSeconds = 0;
                        running = false;
                        expired = true;
                        expireNow = true;
                    } else {
                        int seconds = toSecondsRoundedUp(remainingNanos);
                        remainingSeconds = seconds;

                        // Reset the tick history when a new run begins.
                        if (runGeneration != lastTickGeneration) {
                            lastTickGeneration = runGeneration;
                            lastReportedSecond = -1;
                        }

                        if (seconds != lastReportedSecond) {
                            tickValue = seconds;
                            lastReportedSecond = seconds;
                        } else {
                            // Nothing new to report yet. Sleep until the next
                            // whole-second boundary or a lifecycle change.
                            waitUntilNextSecond(remainingNanos);
                            continue;
                        }
                    }
                }
            }

            // Listener code runs outside stateLock. The worker is the only
            // thread that invokes callbacks, so they cannot overlap.
            if (expireNow && claimExpiry(runGeneration)) {
                fireOnExpired();
            } else if (tickValue >= 0 && claimTick(runGeneration)) {
                fireOnTick(tickValue);
            }
        }
    }

    /**
     * Checks that a computed tick still belongs to the current run. The check
     * and the claim happen under the state lock. A lifecycle method that runs
     * after this check may let the already-claimed tick finish, but it cannot
     * let an unclaimed stale tick start.
     */
    private boolean claimTick(long runGeneration) {
        synchronized (stateLock) {
            return running && !expired && generation == runGeneration;
        }
    }

    /**
     * Atomically claims the expiry callback for the current run. Setting
     * {@code expiryDelivered} here guarantees the expiry runs at most once,
     * even when the listener throws. A generation check cancels a pending
     * expiry that a newer start or reset has already replaced.
     */
    private boolean claimExpiry(long runGeneration) {
        synchronized (stateLock) {
            if (generation != runGeneration || !expired || expiryDelivered) {
                return false;
            }
            expiryDelivered = true;
            return true;
        }
    }

    /**
     * Waits until the state changes. Lifecycle methods use
     * {@link Object#notifyAll()}, so an interrupt from listener code is not
     * needed. If one happens anyway, the state is simply checked again.
     */
    private void waitForStateChange() {
        try {
            stateLock.wait();
        } catch (InterruptedException ex) {
            // Recheck the state and wait again if necessary.
        }
    }

    /**
     * Waits until the next whole-second boundary. The state lock is released
     * while waiting, so lifecycle methods are never blocked by the timer.
     */
    private void waitUntilNextSecond(long remainingNanos) {
        long nanosToNextSecond = remainingNanos % NANOS_PER_SECOND;
        if (nanosToNextSecond == 0L) {
            nanosToNextSecond = NANOS_PER_SECOND;
        }

        long waitMillis = nanosToNextSecond / NANOS_PER_MILLISECOND;
        int waitNanos = (int) (nanosToNextSecond % NANOS_PER_MILLISECOND);
        if (waitMillis == 0L && waitNanos == 0) {
            waitNanos = 1;
        }

        try {
            stateLock.wait(waitMillis, waitNanos);
        } catch (InterruptedException ex) {
            // Recheck the state and wait again if necessary.
        }
    }

    private void fireOnTick(int secondsRemaining) {
        try {
            listener.onTick(secondsRemaining);
        } catch (RuntimeException ex) {
            reportListenerFailure(ex);
        }
    }

    private void fireOnExpired() {
        try {
            listener.onExpired();
        } catch (RuntimeException ex) {
            reportListenerFailure(ex);
        }
    }

    private static void reportListenerFailure(RuntimeException ex) {
        System.err.println("A GameTimer listener failed and was skipped: "
                + ex.getMessage());
    }

    private static int toSecondsRoundedUp(long nanos) {
        return (int) ((nanos + NANOS_PER_SECOND - 1L) / NANOS_PER_SECOND);
    }
}
