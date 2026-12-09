package altherneum.fr.menu.claim;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import altherneum.fr.claim.claim;
import altherneum.fr.claim.claimAction;
import altherneum.fr.claim.claimLevel;
import altherneum.fr.claim.claimManager;
import altherneum.fr.menu.api.customInventory;
import altherneum.fr.text.itemsTranslation;
import altherneum.fr.text.lang;
import altherneum.fr.text.playerLang;

import java.io.IOException;

public class claimMenu {
    public static void open(Player player) throws IOException {
        lang.languages lang = playerLang.getPlayerLang(player);
        Chunk chunk = player.getLocation().getChunk();
        String world = chunk.getWorld().getName();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        claim claim = claimManager.getClaimAt(chunk);
        customInventory inventoryBuilder = new customInventory(customInventory.CustomInventoryType.CLAIM, 27, itemsTranslation.claimMenuTitle(lang, world, chunkX, chunkZ));

        if (claim == null) {
            inventoryBuilder.getInventory().setItem(0, claimItems.ItemStackInfoUnclaimed(lang, world, chunkX, chunkZ, claimManager.getPrice(), claimManager.getClaimLimit(player)));
            claim reserving = claimManager.getReservingClaim(chunk.getWorld(), chunkX, chunkZ, player.getUniqueId());
            if (reserving != null) {
                inventoryBuilder.getInventory().setItem(4, claimItems.ItemStackReserved(lang, reserving.getOwnerName()));
            } else {
                inventoryBuilder.getInventory().setItem(4, claimItems.ItemStackCreate(lang, claimManager.getPrice()));
            }
        }

        else {
            inventoryBuilder.getInventory().setItem(0, claimItems.ItemStackInfo(lang, claim, claimManager.getClaimLimit(player)));
            if (claim.isOwner(player.getUniqueId())) {
                inventoryBuilder.getInventory().setItem(2, claimItems.ItemStackPermissions(lang));
                inventoryBuilder.getInventory().setItem(3, claimItems.ItemStackAddFriend(lang));
                inventoryBuilder.getInventory().setItem(5, claimItems.ItemStackRemoveFriend(lang));
                inventoryBuilder.getInventory().setItem(7, claimItems.ItemStackDelete(lang));
            }

            else {
                inventoryBuilder.getInventory().setItem(4, claimItems.ItemStackReserved(lang, claim.getOwnerName()));
            }
        }

        inventoryBuilder.getInventory().setItem(6, claimItems.ItemStackClaimList(lang, claimManager.getSortedClaims(player.getUniqueId()), claimManager.getClaimLimit(player)));
        inventoryBuilder.getInventory().setItem(8, claimItems.ItemStackBackToCompass(lang));
        player.openInventory(inventoryBuilder.getInventory());
    }

    public static void openPermissions(Player player, claim claim) throws IOException {
        lang.languages lang = playerLang.getPlayerLang(player);
        customInventory inventoryBuilder = new customInventory(customInventory.CustomInventoryType.CLAIM, 54, itemsTranslation.claimPermissionsMenuTitle(lang, claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        claimAction[] actions = claimAction.values();
        for (int i = 0; i < actions.length; i++) {
            claimAction action = actions[i];
            inventoryBuilder.getInventory().setItem(i, claimItems.ItemStackLevelCell(lang, action, claimLevel.OFF, claim.getLevel(action).equals(claimLevel.OFF)));
            inventoryBuilder.getInventory().setItem(9 + i, claimItems.ItemStackLevelCell(lang, action, claimLevel.FRIENDS, claim.getLevel(action).equals(claimLevel.FRIENDS)));
            inventoryBuilder.getInventory().setItem(18 + i, claimItems.ItemStackLevelCell(lang, action, claimLevel.ALL, claim.getLevel(action).equals(claimLevel.ALL)));
        }
        inventoryBuilder.getInventory().setItem(49, claimItems.ItemStackBack(lang));
        inventoryBuilder.getInventory().setItem(53, claimItems.ItemStackClose(lang));
        player.openInventory(inventoryBuilder.getInventory());
    }

    public static void openAddFriend(Player player, claim claim) throws IOException {
        lang.languages lang = playerLang.getPlayerLang(player);
        customInventory inventoryBuilder = new customInventory(customInventory.CustomInventoryType.CLAIM, 54, itemsTranslation.claimAddFriendMenuTitle(lang, claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        int slot = 0;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(claim.getOwner())) {
                continue;
            }
            if (claim.isFriend(onlinePlayer.getUniqueId())) {
                continue;
            }
            if (slot >= 45) {
                break;
            }
            inventoryBuilder.getInventory().setItem(slot, claimItems.ItemStackPlayerHead(lang, onlinePlayer, true));
            slot++;
        }
        if (slot == 0) {
            inventoryBuilder.getInventory().setItem(22, claimItems.ItemStackNoPlayers(lang));
        }
        inventoryBuilder.getInventory().setItem(49, claimItems.ItemStackBack(lang));
        inventoryBuilder.getInventory().setItem(53, claimItems.ItemStackClose(lang));
        player.openInventory(inventoryBuilder.getInventory());
    }

    public static void openRemoveFriend(Player player, claim claim) throws IOException {
        lang.languages lang = playerLang.getPlayerLang(player);
        customInventory inventoryBuilder = new customInventory(customInventory.CustomInventoryType.CLAIM, 54, itemsTranslation.claimRemoveFriendMenuTitle(lang, claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        int slot = 0;
        for (OfflinePlayer friend : claim.getFriendPlayers()) {
            if (slot >= 45) {
                break;
            }
            inventoryBuilder.getInventory().setItem(slot, claimItems.ItemStackPlayerHead(lang, friend, false));
            slot++;
        }
        if (slot == 0) {
            inventoryBuilder.getInventory().setItem(22, claimItems.ItemStackNoFriends(lang));
        }
        inventoryBuilder.getInventory().setItem(49, claimItems.ItemStackBack(lang));
        inventoryBuilder.getInventory().setItem(53, claimItems.ItemStackClose(lang));
        player.openInventory(inventoryBuilder.getInventory());
    }

    public static void openDeleteConfirm(Player player, claim claim) throws IOException {
        lang.languages lang = playerLang.getPlayerLang(player);
        customInventory inventoryBuilder = new customInventory(customInventory.CustomInventoryType.CLAIM, 27, itemsTranslation.claimDeleteMenuTitle(lang, claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        inventoryBuilder.getInventory().setItem(4, claimItems.ItemStackDeleteInfo(lang, claim, claimManager.getPrice()));
        inventoryBuilder.getInventory().setItem(11, claimItems.ItemStackConfirm(lang));
        inventoryBuilder.getInventory().setItem(15, claimItems.ItemStackCancel(lang));
        inventoryBuilder.getInventory().setItem(22, claimItems.ItemStackClose(lang));
        player.openInventory(inventoryBuilder.getInventory());
    }
}
