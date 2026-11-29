package altherneum.fr.commands.player;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import altherneum.fr.claim.claim;
import altherneum.fr.claim.claimManager;
import altherneum.fr.menu.claim.claimMenu;
import altherneum.fr.system.getDataStorage;
import altherneum.fr.text.lang;
import altherneum.fr.text.playerLang;
import altherneum.fr.text.textTranslation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class claimCommand implements CommandExecutor, TabCompleter {
    public ArrayList<String> TotalCmds() {
        ArrayList<String> cmds = new ArrayList<>();
        cmds.add("menu");
        cmds.add("info");
        cmds.add("list");
        cmds.add("add");
        cmds.add("remove");
        cmds.add("delete");
        cmds.add("help");
        cmds.add("reload");
        return cmds;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§4Commande réservée aux joueurs");
            return true;
        }
        try {
            lang.languages lang = playerLang.getPlayerLang(player);
            if (!claimManager.isSurvie()) {
                player.sendMessage(textTranslation.claimOnlySurvie(lang));
                return true;
            }

            if (args.length == 0) {
                claimManager.createClaim(player);
                return true;
            }
            String sub = args[0].toLowerCase();
            if (sub.equals("menu")) {
                claimMenu.open(player);
                return true;
            }

            if (sub.equals("help")) {
                send(player, textTranslation.claimHelp(lang));
                return true;
            }

            if (sub.equals("info")) {
                sendInfo(player, lang);
                return true;
            }

            if (sub.equals("list")) {
                sendList(player, lang);
                return true;
            }

            if (sub.equals("add")) {
                if (args.length < 2) {
                    send(player, textTranslation.claimHelp(lang));
                    return true;
                }
                addFriend(player, lang, args[1]);
                return true;
            }

            if (sub.equals("remove")) {
                if (args.length < 2) {
                    send(player, textTranslation.claimHelp(lang));
                    return true;
                }
                removeFriend(player, lang, args[1]);
                return true;
            }

            if (sub.equals("delete")) {
                claim claim = getOwnedClaim(player, lang);
                if (claim == null) {
                    return true;
                }

                if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
                    player.sendMessage(textTranslation.claimDeleteConfirmPrompt(lang));
                    return true;
                }

                claimManager.deleteClaim(player, claim);
                return true;
            }

            if (sub.equals("reload")) {
                if (!claimManager.isAdmin(player)) {
                    player.sendMessage(textTranslation.claimNoPermission(lang));
                    return true;
                }

                claimManager.reload();
                player.sendMessage(textTranslation.claimReloaded(lang));
                return true;
            }
            send(player, textTranslation.claimHelp(lang));
        } catch (IOException e) {
        }
        return true;
    }

    private void send(Player player, String message) {
        player.sendMessage(message.split("\n"));
    }

    private void sendInfo(Player player, lang.languages lang) throws IOException {
        claim claim = claimManager.getClaimAt(player.getLocation());
        if (claim != null) {
            send(player, textTranslation.claimInfoChat(lang, claim.getOwnerName(), claim.getWorld(), claim.getChunkX(), claim.getChunkZ(), claim.getFriendNames()));
            return;
        }

        Chunk chunk = player.getLocation().getChunk();
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        String world = player.getWorld().getName();
        claim reserving = claimManager.getReservingClaim(player.getWorld(), chunkX, chunkZ, player.getUniqueId());

        if (reserving != null) {
            player.sendMessage(textTranslation.claimReservedInfoChat(lang, reserving.getOwnerName()));
        }
        else {
            send(player, textTranslation.claimInfoUnclaimedChat(lang, world, chunkX, chunkZ, claimManager.getPrice()));
        }
    }

    private void sendList(Player player, lang.languages lang) throws IOException {
        List<claim> claims = claimManager.getClaims(player.getUniqueId());
        int limit = claimManager.getClaimLimit(player);
        player.sendMessage(textTranslation.claimListHeader(lang, claims.size(), limit));

        if (claims.isEmpty()) {
            player.sendMessage(textTranslation.claimListEmpty(lang));
            return;
        }

        for (claim claim : claims) {
            player.sendMessage(textTranslation.claimListItem(lang, claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        }
    }

    private void addFriend(Player player, lang.languages lang, String name) throws IOException {
        claim claim = getOwnedClaim(player, lang);
        if (claim == null) {
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(name);

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(textTranslation.claimSelf(lang));
            return;
        }

        if (!getDataStorage.playerExist(target)) {
            player.sendMessage(textTranslation.claimFriendNotFound(lang, name));
            return;
        }
        String targetName = target.getName() != null ? target.getName() : name;

        if (claim.isFriend(target.getUniqueId())) {
            player.sendMessage(textTranslation.claimAlreadyFriend(lang, targetName));
            return;
        }
        claim.addFriend(target.getUniqueId());
        claim.save();
        player.sendMessage(textTranslation.claimFriendAdded(lang, targetName));
    }

    private void removeFriend(Player player, lang.languages lang, String name) throws IOException {
        claim claim = getOwnedClaim(player, lang);
        if (claim == null) {
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(name);
        if (!claim.isFriend(target.getUniqueId())) {
            player.sendMessage(textTranslation.claimNotFriend(lang, name));
            return;
        }

        String targetName = target.getName() != null ? target.getName() : name;
        claim.removeFriend(target.getUniqueId());
        claim.save();
        player.sendMessage(textTranslation.claimFriendRemoved(lang, targetName));
    }

    private claim getOwnedClaim(Player player, lang.languages lang) throws IOException {
        claim claim = claimManager.getClaimAt(player.getLocation());
        if (claim == null) {
            player.sendMessage(textTranslation.claimNoClaimHere(lang));
            return null;
        }

        if (!claim.isOwner(player.getUniqueId()) && !claimManager.isAdmin(player)) {
            player.sendMessage(textTranslation.claimNotOwner(lang));
            return null;
        }
        return claim;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            for (String cmd : TotalCmds()) {
                if (cmd.startsWith(args[0].toLowerCase())) {
                    result.add(cmd);
                }
            }
            return result;
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("add") || sub.equals("remove")) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (online.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        result.add(online.getName());
                    }
                }
            } else if (sub.equals("delete")) {
                result.add("confirm");
            }
        }
        return result;
    }
}
