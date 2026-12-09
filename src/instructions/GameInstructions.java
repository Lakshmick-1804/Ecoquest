package instructions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Content for one per-game instruction screen.
 *
 * The screen renders every list below, so adding a game or changing a rule does
 * not require another hand-copied instructions page.
 */
public final class GameInstructions {
    public enum Visual { NONE, RIVER_COLORS, FOREST_LEGEND, COASTAL_PLAN, ENERGY_GRID }

    public static final class Control {
        private final String key;
        private final String action;

        public Control(String key, String action) {
            this.key = key;
            this.action = action;
        }

        public String getKey() { return key; }
        public String getAction() { return action; }
    }

    public static final class Builder {
        private final int levelNumber;
        private final String title;
        private final String subtitle;
        private final String goal;
        private final List<Control> controls = new ArrayList<Control>();
        private final List<String> howToPlay = new ArrayList<String>();
        private final List<String> rules = new ArrayList<String>();
        private final List<String> resources = new ArrayList<String>();
        private final List<String> scoring = new ArrayList<String>();
        private final List<String> specialMechanics = new ArrayList<String>();
        private final List<String> win = new ArrayList<String>();
        private final List<String> lose = new ArrayList<String>();
        private boolean timed = true;
        private String note = "";
        private Visual visual = Visual.NONE;

        public Builder(int levelNumber, String title, String subtitle, String goal) {
            this.levelNumber = levelNumber;
            this.title = title;
            this.subtitle = subtitle;
            this.goal = goal;
        }

        public Builder control(String key, String action) {
            controls.add(new Control(key, action));
            return this;
        }

        public Builder step(String text) {
            howToPlay.add(text);
            return this;
        }

        public Builder rule(String text) {
            rules.add(text);
            return this;
        }

        public Builder resource(String text) {
            resources.add(text);
            return this;
        }

        public Builder scoring(String text) {
            scoring.add(text);
            return this;
        }

        public Builder special(String text) {
            specialMechanics.add(text);
            return this;
        }

        public Builder win(String text) {
            win.add(text);
            return this;
        }

        public Builder lose(String text) {
            lose.add(text);
            return this;
        }

        public Builder timed(boolean timed) {
            this.timed = timed;
            return this;
        }

        public Builder note(String note) {
            this.note = note;
            return this;
        }

        public Builder visual(Visual visual) {
            this.visual = visual;
            return this;
        }

        public GameInstructions build() {
            return new GameInstructions(this);
        }
    }

    private final int levelNumber;
    private final String title;
    private final String subtitle;
    private final String goal;
    private final List<Control> controls;
    private final List<String> howToPlay;
    private final List<String> rules;
    private final List<String> resources;
    private final List<String> scoring;
    private final List<String> specialMechanics;
    private final List<String> win;
    private final List<String> lose;
    private final boolean timed;
    private final String note;
    private final Visual visual;

    private GameInstructions(Builder builder) {
        levelNumber = builder.levelNumber;
        title = builder.title;
        subtitle = builder.subtitle;
        goal = builder.goal;
        controls = Collections.unmodifiableList(new ArrayList<Control>(builder.controls));
        howToPlay = Collections.unmodifiableList(new ArrayList<String>(builder.howToPlay));
        rules = Collections.unmodifiableList(new ArrayList<String>(builder.rules));
        resources = Collections.unmodifiableList(new ArrayList<String>(builder.resources));
        scoring = Collections.unmodifiableList(new ArrayList<String>(builder.scoring));
        specialMechanics = Collections.unmodifiableList(new ArrayList<String>(builder.specialMechanics));
        win = Collections.unmodifiableList(new ArrayList<String>(builder.win));
        lose = Collections.unmodifiableList(new ArrayList<String>(builder.lose));
        timed = builder.timed;
        note = builder.note;
        visual = builder.visual;
    }

    public int getLevelNumber() { return levelNumber; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getGoal() { return goal; }
    public List<Control> getControls() { return controls; }
    public List<String> getHowToPlay() { return howToPlay; }
    public List<String> getRules() { return rules; }
    public List<String> getResources() { return resources; }
    public List<String> getScoring() { return scoring; }
    public List<String> getSpecialMechanics() { return specialMechanics; }
    public List<String> getWin() { return win; }
    public List<String> getLose() { return lose; }
    public boolean isTimed() { return timed; }
    public String getNote() { return note; }
    public Visual getVisual() { return visual; }
}
