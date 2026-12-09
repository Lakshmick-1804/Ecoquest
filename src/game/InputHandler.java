package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/**
 * Keyboard input state for the game.
 */
public class InputHandler extends KeyAdapter {
    private final Set<Integer> pressed = new HashSet<Integer>();
    private boolean interactPressed;
    private boolean inventoryPressed;
    private boolean pausePressed;
    private boolean enterPressed;
    private boolean restartPressed;
    private boolean menuPressed;

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        pressed.add(code);
        if (code == KeyEvent.VK_E) interactPressed = true;
        if (code == KeyEvent.VK_I) inventoryPressed = true;
        if (code == KeyEvent.VK_ESCAPE) pausePressed = true;
        if (code == KeyEvent.VK_ENTER) enterPressed = true;
        if (code == KeyEvent.VK_R) restartPressed = true;
        if (code == KeyEvent.VK_M) menuPressed = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pressed.remove(e.getKeyCode());
    }

    public boolean isUp() { return pressed.contains(KeyEvent.VK_W) || pressed.contains(KeyEvent.VK_UP); }
    public boolean isDown() { return pressed.contains(KeyEvent.VK_S) || pressed.contains(KeyEvent.VK_DOWN); }
    public boolean isLeft() { return pressed.contains(KeyEvent.VK_A) || pressed.contains(KeyEvent.VK_LEFT); }
    public boolean isRight() { return pressed.contains(KeyEvent.VK_D) || pressed.contains(KeyEvent.VK_RIGHT); }

    public boolean consumeInteract() { boolean v = interactPressed; interactPressed = false; return v; }
    public boolean consumeInventory() { boolean v = inventoryPressed; inventoryPressed = false; return v; }
    public boolean consumePause() { boolean v = pausePressed; pausePressed = false; return v; }
    public boolean consumeEnter() { boolean v = enterPressed; enterPressed = false; return v; }
    public boolean consumeRestart() { boolean v = restartPressed; restartPressed = false; return v; }
    public boolean consumeMenu() { boolean v = menuPressed; menuPressed = false; return v; }
}
