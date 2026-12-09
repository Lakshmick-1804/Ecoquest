package player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Player inventory with limited capacity (total item units).
 */
public class Inventory {
    private final int capacity;
    private final Map<String, InventoryItem> items = new LinkedHashMap<String, InventoryItem>();

    public Inventory(int capacity) {
        this.capacity = Math.max(1, capacity);
    }

    public int getCapacity() { return capacity; }

    public int getUsedSpace() {
        int total = 0;
        for (InventoryItem item : items.values()) total += item.getQuantity();
        return total;
    }

    public int getFreeSpace() { return Math.max(0, capacity - getUsedSpace()); }

    public boolean canAdd(int amount) { return amount >= 0 && getUsedSpace() + amount <= capacity; }

    public boolean addItem(String id, String name, int amount) {
        if (amount <= 0) return false;
        if (!canAdd(amount)) return false;
        InventoryItem existing = items.get(id);
        if (existing == null) items.put(id, new InventoryItem(id, name, amount));
        else existing.add(amount);
        return true;
    }

    public boolean removeItem(String id, int amount) {
        InventoryItem existing = items.get(id);
        if (existing == null || existing.getQuantity() < amount) return false;
        existing.remove(amount);
        if (existing.getQuantity() == 0) items.remove(id);
        return true;
    }

    public int getCount(String id) {
        InventoryItem item = items.get(id);
        return item == null ? 0 : item.getQuantity();
    }

    public boolean has(String id, int amount) { return getCount(id) >= amount; }

    public List<InventoryItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<InventoryItem>(items.values()));
    }

    public void clear() { items.clear(); }
}
