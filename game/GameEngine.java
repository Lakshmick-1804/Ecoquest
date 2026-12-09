package game;

import entity.PlayerEntity;
import levels.EnvironmentLevel;
import missions.MissionResult;
import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import objects.GameObject;
import player.Inventory;
import player.PlayerProfile;
import world.GameMap;

import java.util.List;

/**
 * Core gameplay engine: owns player, map, mission state, and rules.
 */
public class GameEngine {
    private final CollisionManager collisionManager = new CollisionManager();
    private final Camera camera = new Camera();

    private EnvironmentLevel level;
    private GameMap map;
    private PlayerEntity player;
    private MissionState mission;
    private Inventory inventory;
    private PlayerProfile profile;

    private boolean paused = false;
    private boolean inventoryOpen = false;
    private String prompt = "";
    private MissionResult lastResult;

    public void startLevel(EnvironmentLevel level, PlayerProfile profile) {
        this.level = level;
        this.profile = profile;
        this.map = level.createMap();
        this.player = new PlayerEntity(map.getSpawnX(), map.getSpawnY());
        this.mission = new MissionState(level.getName(), level.getTimeLimitSeconds());
        this.inventory = new Inventory(8);
        this.paused = false;
        this.inventoryOpen = false;
        this.lastResult = null;
        this.prompt = "Use WASD to move. Press E near objects to interact.";
        level.setupMission(mission);
        mission.setMessage(level.getDescription());
    }

    public void clearMission() {
        level = null;
        map = null;
        profile = null;
        player = null;
        mission = null;
        inventory = null;
        paused = false;
        inventoryOpen = false;
        lastResult = null;
        prompt = "";
    }

    public void update(InputHandler input, int viewW, int viewH) {
        if (level == null || mission == null || player == null) return;

        if (input.consumePause()) {
            if (inventoryOpen) inventoryOpen = false;
            else paused = !paused;
        }
        if (input.consumeInventory() && !paused) inventoryOpen = !inventoryOpen;

        if (!paused && !inventoryOpen && !mission.isCompleted() && !mission.isFailed()) {
            applyMovement(input);
            updatePrompt();
            if (input.consumeInteract()) {
                interact();
            }
        } else {
            // consume interact so it doesn't stack
            input.consumeInteract();
        }

        camera.update(player, map, viewW, viewH);
        if (mission.isCompleted() || mission.isFailed()) finalizeResult();
    }

    private void applyMovement(InputHandler input) {
        double dx = 0;
        double dy = 0;
        double speed = player.getSpeed();
        if (input.isUp()) dy -= speed;
        if (input.isDown()) dy += speed;
        if (input.isLeft()) dx -= speed;
        if (input.isRight()) dx += speed;
        if (dx == 0 && dy == 0) { player.tickIdle(); return; }
        if (dx != 0 && dy != 0) { double inv = 1.0 / Math.sqrt(2); dx *= inv; dy *= inv; }

        double nx = player.getX() + dx;
        double ny = player.getY() + dy;
        boolean moved = false;
        if (collisionManager.canMove(player, nx, ny, map)) {
            player.setPosition(nx, ny);
            if (Math.abs(dx) > Math.abs(dy)) player.setDirection(dx > 0 ? "right" : "left");
            else player.setDirection(dy > 0 ? "down" : "up");
            moved = true;
        } else if (collisionManager.canMove(player, nx, player.getY(), map)) {
            player.setPosition(nx, player.getY());
            player.setDirection(dx > 0 ? "right" : "left");
            moved = true;
        } else if (collisionManager.canMove(player, player.getX(), ny, map)) {
            player.setPosition(player.getX(), ny);
            player.setDirection(dy > 0 ? "down" : "up");
            moved = true;
        }
        player.setMoving(moved);
        if (moved) player.tickAnim();
    }

    public void tickSecond() {
        if (mission == null || paused || inventoryOpen || mission.isCompleted() || mission.isFailed()) return;
        mission.tickSecond();
        if (!mission.isFailed() && !mission.isCompleted() && level != null) {
            level.onSecond(mission, inventory);
            mission.checkCompletion();
        }
        if (mission.isFailed() || mission.isCompleted()) {
            finalizeResult();
        }
    }

    private void updatePrompt() {
        prompt = "";
        GameObject nearest = nearestInteractive();
        if (nearest != null) {
            prompt = nearest.getPrompt();
        }
    }

    private GameObject nearestInteractive() {
        if (map == null || player == null) return null;
        List<GameObject> objects = map.getObjects();
        GameObject best = null;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < objects.size(); i++) {
            GameObject obj = objects.get(i);
            if (!obj.isActive()) continue;
            if (obj.isNear(player, 52)) {
                double dx = (obj.getX() + obj.getWidth() / 2.0) - (player.getX() + player.getWidth() / 2.0);
                double dy = (obj.getY() + obj.getHeight() / 2.0) - (player.getY() + player.getHeight() / 2.0);
                double d = dx * dx + dy * dy;
                if (d < bestDist) { bestDist = d; best = obj; }
            }
        }
        return best;
    }

    private void interact() {
        GameObject obj = nearestInteractive();
        if (obj == null) {
            mission.setMessage("Nothing nearby to interact with. Move closer and press E.");
            return;
        }
        obj.interact(this);
        if (mission.isCompleted() || mission.isFailed()) finalizeResult();
    }

    public void collectItem(CollectibleItem item) {
        if (level == null || mission == null) return;
        boolean handled = level.handleCollect(item, mission, inventory);
        if (!handled) {
            if (inventory.addItem(item.getItemId(), item.getItemName(), item.getAmount())) {
                item.setActive(false);
                mission.addScore(item.getScoreValue());
                mission.setMessage("Collected " + item.getItemName() + ".");
            } else {
                mission.setMessage("Inventory full.");
            }
        }
    }

    public void interactWithStation(DepositStation station) {
        if (level == null || mission == null) return;
        boolean handled = level.handleStationInteraction(station, mission, inventory);
        if (!handled) {
            mission.setMessage("Nothing to do here right now.");
        }
    }

    public void interactCustom(GameObject object) {
        if (level == null || mission == null) return;
        boolean handled = level.handleCustomInteraction(object, mission, inventory);
        if (!handled) {
            mission.setMessage("Nothing to do here right now.");
        }
    }

    private void finalizeResult() {
        if (lastResult != null || mission == null) return;
        lastResult = mission.toResult();
        // Eco points, scores and completion are applied centrally by GameSession
        // when the mission result reaches the frame, for every game type.
    }

    public MissionResult getLastResult() {
        if (lastResult == null && mission != null && (mission.isCompleted() || mission.isFailed())) finalizeResult();
        return lastResult;
    }

    public EnvironmentLevel getLevel() { return level; }
    public GameMap getMap() { return map; }
    public PlayerEntity getPlayer() { return player; }
    public MissionState getMission() { return mission; }
    public Inventory getInventory() { return inventory; }
    public PlayerProfile getProfile() { return profile; }
    public Camera getCamera() { return camera; }
    public boolean isPaused() { return paused; }
    public boolean isInventoryOpen() { return inventoryOpen; }
    public String getPrompt() { return prompt; }
    public void setPaused(boolean paused) { this.paused = paused; }
}
