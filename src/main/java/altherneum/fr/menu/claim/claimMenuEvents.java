package altherneum.fr.menu.claim;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import altherneum.fr.claim.claim;
import altherneum.fr.claim.claimAction;
import altherneum.fr.claim.claimLevel;
import altherneum.fr.claim.claimManager;
import altherneum.fr.menu.api.customInventory;
import altherneum.fr.menu.api.persistentData;
import altherneum.fr.menu.compass.compassMenu;
import altherneum.fr.text.itemsTranslation;
import altherneum.fr.text.lang;
import altherneum.fr.text.playerLang;
import altherneum.fr.text.textTranslation;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

public class claimMenuEvents implements Listener {
    @EventHandler
    public void onClick(InventoryClickEvent e) throws IOException, ParseException {
        if (e.getCurrentItem() != null) {
            if (e.getWhoClicked() instanceof Player) {
                Player player = (Player) e.getWhoClicked();
                if (claimManager.isSurvie()) {
                    if (e.getView().getTopInventory().getHolder() instanceof customInventory) {
                        ItemStack item = e.getCurrentItem();
                        lang.languages lang = playerLang.getPlayerLang(player);

                        if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claim)) {
                            claimMenu.open(player);
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimbackcompass)) {
                            compassMenu.menuCompass(player);
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimback)) {
                            claimMenu.open(player);
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimclose)) {
                            player.closeInventory();
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimcancel)) {
                            claimMenu.open(player);
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimcreate)) {
                            claimManager.createClaim(player);
                            claimMenu.open(player);
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimpermissions)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    claimMenu.openPermissions(player, claim);
                                }
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimaddfriend)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    claimMenu.openAddFriend(player, claim);
                                }
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimremovefriend)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    claimMenu.openRemoveFriend(player, claim);
                                }
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimdelete)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    claimMenu.openDeleteConfirm(player, claim);
                                }
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimdeleteconfirm)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claimManager.deleteClaim(player, claim)) {
                                    player.closeInventory();
                                } else {
                                    claimMenu.open(player);
                                }
                            } else {
                                claimMenu.open(player);
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimactioncell)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    String actionKey = persistentData.getPersistentDataItemStack(item, "claim_action");
                                    String levelKey = persistentData.getPersistentDataItemStack(item, "claim_level");
                                    if (actionKey != null) {
                                        if (levelKey != null) {
                                            try {
                                                claimAction action = claimAction.valueOf(actionKey);
                                                claimLevel level = claimLevel.valueOf(levelKey);
                                                claim.setLevel(action, level);
                                                claim.save();
                                                player.sendMessage(textTranslation.claimLevelChanged(lang, itemsTranslation.claimActionName(lang, action), itemsTranslation.claimLevelName(lang, level)));
                                                claimMenu.openPermissions(player, claim);
                                            } catch (IllegalArgumentException ignored) {
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else if (persistentData.hasPersistentDataItemStack(item, persistentData.customKey.claimplayerhead)) {
                            claim claim = claimManager.getClaimAt(player.getLocation());
                            if (claim != null) {
                                if (claim.isOwner(player.getUniqueId())) {
                                    String uuidString = persistentData.getPersistentDataItemStack(item, "claim_player_uuid");
                                    String action = persistentData.getPersistentDataItemStack(item, "claim_player_action");
                                    if (uuidString != null) {
                                        if (action != null) {
                                            try {
                                                UUID uuid = UUID.fromString(uuidString);
                                                OfflinePlayer target = Bukkit.getOfflinePlayer(uuid);
                                                String name;
                                                if (target.getName() != null) {
                                                    name = target.getName();
                                                } else {
                                                    name = uuid.toString();
                                                }

                                                if (action.equalsIgnoreCase("add")) {
                                                    if (claim.isFriend(uuid)) {
                                                        player.sendMessage(textTranslation.claimAlreadyFriend(lang, name));
                                                    } else {
                                                        claim.addFriend(uuid);
                                                        claim.save();
                                                        player.sendMessage(textTranslation.claimFriendAdded(lang, name));
                                                    }
                                                    claimMenu.openAddFriend(player, claim);
                                                }

                                                else if (action.equalsIgnoreCase("remove")) {
                                                    if (claim.isFriend(uuid)) {
                                                        claim.removeFriend(uuid);
                                                        claim.save();
                                                        player.sendMessage(textTranslation.claimFriendRemoved(lang, name));
                                                    } else {
                                                        player.sendMessage(textTranslation.claimNotFriend(lang, name));
                                                    }
                                                    claimMenu.openRemoveFriend(player, claim);
                                                }
                                            } catch (IllegalArgumentException ignored) {
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
