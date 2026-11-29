package altherneum.fr.menu.claim;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import altherneum.fr.claim.claim;
import altherneum.fr.claim.claimAction;
import altherneum.fr.claim.claimLevel;
import altherneum.fr.menu.api.persistentData;
import altherneum.fr.text.itemsTranslation;
import altherneum.fr.text.lang;

import java.util.ArrayList;
import java.util.List;

public class claimItems {
    public static ItemStack ItemStackClaim(lang.languages lang) {
        ItemStack is = new ItemStack(Material.SHIELD);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimMainMenuTitle(lang));
        meta.setLore(itemsTranslation.claimMainMenuLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claim);
        return is;
    }

    public static ItemStack ItemStackInfo(lang.languages lang, claim claim, int limit) {
        ItemStack is = new ItemStack(Material.BOOK);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimInfoTitle(lang));
        meta.setLore(itemsTranslation.claimInfoLore(lang, claim, limit));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackInfoUnclaimed(lang.languages lang, String world, int chunkX, int chunkZ, int price, int limit) {
        ItemStack is = new ItemStack(Material.BOOK);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimInfoUnclaimedTitle(lang));
        meta.setLore(itemsTranslation.claimInfoUnclaimedLore(lang, world, chunkX, chunkZ, price, limit));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackReserved(lang.languages lang, String owner) {
        ItemStack is = new ItemStack(Material.BARRIER);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimInfoReservedTitle(lang));
        meta.setLore(itemsTranslation.claimInfoReservedLore(lang, owner));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackCreate(lang.languages lang, int price) {
        ItemStack is = new ItemStack(Material.GRASS_BLOCK);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimCreateTitle(lang));
        meta.setLore(itemsTranslation.claimCreateLore(lang, price));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimcreate);
        return is;
    }

    public static ItemStack ItemStackPermissions(lang.languages lang) {
        ItemStack is = new ItemStack(Material.COMPARATOR);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimPermissionsTitle(lang));
        meta.setLore(itemsTranslation.claimPermissionsLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimpermissions);
        return is;
    }

    public static ItemStack ItemStackAddFriend(lang.languages lang) {
        ItemStack is = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimAddFriendTitle(lang));
        meta.setLore(itemsTranslation.claimAddFriendLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimaddfriend);
        return is;
    }

    public static ItemStack ItemStackRemoveFriend(lang.languages lang) {
        ItemStack is = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimRemoveFriendTitle(lang));
        meta.setLore(itemsTranslation.claimRemoveFriendLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimremovefriend);
        return is;
    }

    public static ItemStack ItemStackDelete(lang.languages lang) {
        ItemStack is = new ItemStack(Material.BARRIER);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimDeleteTitle(lang));
        meta.setLore(itemsTranslation.claimDeleteLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimdelete);
        return is;
    }

    public static ItemStack ItemStackBack(lang.languages lang) {
        ItemStack is = new ItemStack(Material.ARROW);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimBackTitle(lang));
        meta.setLore(itemsTranslation.claimBackLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimback);
        return is;
    }

    public static ItemStack ItemStackBackToCompass(lang.languages lang) {
        ItemStack is = new ItemStack(Material.COMPASS);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimBackTitle(lang));
        meta.setLore(itemsTranslation.claimBackLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimbackcompass);
        return is;
    }

    public static ItemStack ItemStackClose(lang.languages lang) {
        ItemStack is = new ItemStack(Material.OAK_DOOR);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimCloseTitle(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimclose);
        return is;
    }

    public static ItemStack ItemStackConfirm(lang.languages lang) {
        ItemStack is = new ItemStack(Material.LIME_CONCRETE);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimConfirmTitle(lang));
        meta.setLore(itemsTranslation.claimConfirmLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimdeleteconfirm);
        return is;
    }

    public static ItemStack ItemStackCancel(lang.languages lang) {
        ItemStack is = new ItemStack(Material.RED_CONCRETE);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimCancelTitle(lang));
        meta.setLore(itemsTranslation.claimCancelLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimcancel);
        return is;
    }

    public static ItemStack ItemStackDeleteInfo(lang.languages lang, claim claim, int price) {
        ItemStack is = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimDeleteInfoTitle(lang));
        meta.setLore(itemsTranslation.claimDeleteInfoLore(lang, claim, price));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackActionHeader(lang.languages lang, claimAction action) {
        ItemStack is = new ItemStack(action.getIcon());
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimActionName(lang, action));
        meta.setLore(itemsTranslation.claimActionLore(lang, action));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackLevelCell(lang.languages lang, claimAction action, claimLevel level, boolean selected) {
        Material material;
        if (selected) {
            material = action.getIcon();
        }

        else {
            switch (level) {
                case FRIENDS:
                    material = Material.YELLOW_STAINED_GLASS_PANE;
                    break;
                case ALL:
                    material = Material.LIME_STAINED_GLASS_PANE;
                    break;
                case OFF:
                default:
                    material = Material.RED_STAINED_GLASS_PANE;
                    break;
            }
        }

        ItemStack is = new ItemStack(material);
        ItemMeta meta = is.getItemMeta();
        if (selected) {
            meta.setDisplayName(itemsTranslation.claimLevelName(lang, level) + " §7- "
                    + itemsTranslation.claimActionName(lang, action));
            meta.setLore(itemsTranslation.claimLevelSelectedLore(lang));
        } else {
            meta.setDisplayName(itemsTranslation.claimLevelName(lang, level));
            meta.setLore(itemsTranslation.claimLevelClickLore(lang));
        }
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimactioncell);
        persistentData.setPersistentDataItemStack(is, "claim_action", action.name());
        persistentData.setPersistentDataItemStack(is, "claim_level", level.name());
        return is;
    }

    public static ItemStack ItemStackPlayerHead(lang.languages lang, OfflinePlayer offlinePlayer, boolean add) {
        ItemStack is = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) is.getItemMeta();
        meta.setOwningPlayer(offlinePlayer);
        String playerName = offlinePlayer.getName() != null ? offlinePlayer.getName()
                : offlinePlayer.getUniqueId().toString();
        meta.setDisplayName("§r§6§l" + playerName);
        ArrayList<String> lore = new ArrayList<>();
        lore.add("");
        if (add) {
            lore.addAll(itemsTranslation.claimPlayerHeadAddLore(lang, offlinePlayer));
        } else {
            lore.addAll(itemsTranslation.claimPlayerHeadRemoveLore(lang, offlinePlayer));
        }
        lore.add("");
        meta.setLore(lore);
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claimplayerhead);
        persistentData.setPersistentDataItemStack(is, "claim_player_uuid", offlinePlayer.getUniqueId().toString());
        if (add) {
            persistentData.setPersistentDataItemStack(is, "claim_player_action", "add");
        } else {
            persistentData.setPersistentDataItemStack(is, "claim_player_action", "remove");
        }
        return is;
    }

    public static ItemStack ItemStackNoFriends(lang.languages lang) {
        ItemStack is = new ItemStack(Material.BARRIER);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimNoFriendsTitle(lang));
        meta.setLore(itemsTranslation.claimNoFriendsLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static ItemStack ItemStackNoPlayers(lang.languages lang) {
        ItemStack is = new ItemStack(Material.BARRIER);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(itemsTranslation.claimNoPlayersTitle(lang));
        meta.setLore(itemsTranslation.claimNoPlayersLore(lang));
        is.setItemMeta(meta);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.custom);
        persistentData.setPersistentDataItemStack(is, persistentData.customKey.claiminfo);
        return is;
    }

    public static List<ItemStack> ItemStackPlayerHeads(lang.languages lang, List<OfflinePlayer> players, boolean add) {
        List<ItemStack> items = new ArrayList<>();
        for (OfflinePlayer player : players) {
            items.add(ItemStackPlayerHead(lang, player, add));
        }
        return items;
    }
}
