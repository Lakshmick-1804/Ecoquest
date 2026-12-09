package player;

/**
 * A simple inventory item stack (name + quantity).
 */
public class InventoryItem {
    private final String id;
    private final String name;
    private int quantity;

    public InventoryItem(String id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = Math.max(0, quantity);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public void add(int amount) { quantity += Math.max(0, amount); }
    public void remove(int amount) { quantity = Math.max(0, quantity - amount); }
}
