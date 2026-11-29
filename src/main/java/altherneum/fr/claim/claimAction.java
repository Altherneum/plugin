package altherneum.fr.claim;

import org.bukkit.Material;

public enum claimAction {
    BREAK("break", Material.IRON_PICKAXE),
    PLACE("place", Material.GRASS_BLOCK),
    CONTAINER("container", Material.CHEST),
    INTERACT("interact", Material.OAK_DOOR),
    PLACE_ITEM("place-item", Material.OAK_BOAT),
    KILL_PASSIVE("kill-passive", Material.COW_SPAWN_EGG),
    KILL_HOSTILE("kill-hostile", Material.ZOMBIE_HEAD),
    ENTITY_INTERACT("entity-interact", Material.VILLAGER_SPAWN_EGG),
    PVP("pvp", Material.IRON_SWORD);

    private final String key;
    private final Material icon;

    claimAction(String key, Material icon) {
        this.key = key;
        this.icon = icon;
    }

    public String getKey() {
        return key;
    }

    public Material getIcon() {
        return icon;
    }

    public static claimAction fromKey(String key) {
        if (key == null) {
            return null;
        }
        for (claimAction action : values()) {
            if (action.key.equalsIgnoreCase(key)) {
                return action;
            }
        }
        return null;
    }
}
