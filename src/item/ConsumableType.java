package item;

import entity.item.ClusterGrenadeItem;
import entity.item.Hyperfire;
import entity.item.Item;
import entity.item.ShieldItem;
import entity.ShipType;
import java.util.function.Supplier;

/** Connects saved consumable IDs with the items used during play. */
public enum ConsumableType {
    HYPERFIRE("item.hyperfire", () -> new Hyperfire(0, 0)),
    CLUSTER_GRENADE("item.cluster-grenade", () -> new ClusterGrenadeItem(0, 0)),
    ENERGY_SHIELD("item.energy-shield", () -> new ShieldItem(0, 0));

    private final String id;
    private final Supplier<Item> itemFactory;

    ConsumableType(String id, Supplier<Item> itemFactory) {
        this.id = id;
        this.itemFactory = itemFactory;
    }

    public String getId() {
        return id;
    }

    public Item createItem() {
        return itemFactory.get();
    }

    public boolean canEquip(ShipType ship) {
        return ship != null && (this != ENERGY_SHIELD || ship.isShieldCapable());
    }

    public static ConsumableType forId(String id) {
        for (ConsumableType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}
