package altherneum.fr.claim;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import altherneum.fr.system.ServerBootFile;
import altherneum.fr.system.getDataStorage;
import altherneum.fr.system.gold;
import altherneum.fr.system.tags;
import altherneum.fr.text.lang;
import altherneum.fr.text.playerLang;
import altherneum.fr.text.textTranslation;
import altherneum.fr.world.api.BuildRules;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class claimManager {
    private static final Map<String, claim> claims = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> lastMessage = new ConcurrentHashMap<>();
    private static final Map<UUID, claim> lastZone = new ConcurrentHashMap<>();
    private static FileConfiguration config;

    public static void load() {
        claims.clear();
        lastZone.clear();
        if (!isSurvie()) {
            return;
        }

        loadConfig();

        File folder = getDataStorage.claimsFolder();
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            String fileName = file.getName();
            if (!file.isFile() || !fileName.endsWith(".yml")) {
                continue;
            }

            if (fileName.equalsIgnoreCase("config.yml")) {
                continue;
            }

            // Format : {chunkX}.{chunkZ}.{monde}.yml
            String nameWithoutExtension = fileName.substring(0, fileName.length() - 4);
            String[] parts = nameWithoutExtension.split("\\.", 3);
            if (parts.length < 3) {
                continue;
            }

            try {
                int chunkX = Integer.parseInt(parts[0]);
                int chunkZ = Integer.parseInt(parts[1]);
                String world = parts[2];

                if (world.isEmpty()) {
                    continue;
                }

                claim loaded = claim.load(world, chunkX, chunkZ, file);

                if (loaded != null) {
                    claims.put(loaded.getKey(), loaded);
                }
            } catch (NumberFormatException e) {
                Bukkit.getLogger().log(Level.WARNING, "Claim invalide : " + fileName, e);
            }
        }
    }

    public static void loadConfig() {
        File file = getDataStorage.claimsConfigFile();
        if (!file.exists()) {
            config = new YamlConfiguration();
            config.set("price", 5000);
            config.set("allow-claim-in-spawn", false);
            config.set("limits.default", 5);
            config.set("limits.Aventurier", 10);
            config.set("limits.Soldat", 20);
            config.set("limits.Admin", -1);

            try {
                if (file.getParentFile() != null && !file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                config.save(file);
            } catch (IOException e) {
                Bukkit.getLogger().log(Level.WARNING, "Impossible de créer la configuration des claims", e);
            }
        } else {
            config = YamlConfiguration.loadConfiguration(file);
        }
    }

    public static void reload() {
        load();
    }

    public static FileConfiguration getConfig() {
        if (config == null) {
            loadConfig();
        }
        return config;
    }

    public static int getPrice() {
        return getConfig().getInt("price", 5000);
    }

    public static boolean isSurvie() {
        return ServerBootFile.getServerType() != null && ServerBootFile.getServerType().equals(ServerBootFile.serverType.Survie);
    }

    public static boolean isSpawnWorld(String worldName) {
        if (worldName == null) {
            return false;
        }
        return worldName.equalsIgnoreCase("Spawn") || worldName.startsWith("Spawn");
    }

    public static boolean isProtectedZone(Player player) {
        if (player == null || player.getWorld() == null) {
            return true;
        }

        String worldName = player.getWorld().getName();
        if (isSpawnWorld(worldName)) {
            return !getConfig().getBoolean("allow-claim-in-spawn", false);
        }

        if (worldName.startsWith("i.") || worldName.startsWith("Mine.") || worldName.startsWith("RPG")) {
            return true;
        }

        try {
            return !BuildRules.GetCanBuild(player);
        } catch (IOException e) {
            return true;
        }
    }

    public static claim getClaim(String world, int chunkX, int chunkZ) {
        return claims.get(claim.key(world, chunkX, chunkZ));
    }

    public static claim getClaim(World world, int chunkX, int chunkZ) {
        if (world == null) {
            return null;
        }
        return getClaim(world.getName(), chunkX, chunkZ);
    }

    public static claim getClaimAt(Location location) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        return getClaimAt(location.getChunk());
    }

    public static claim getClaimAt(Block block) {
        if (block == null) {
            return null;
        }
        return getClaimAt(block.getLocation());
    }

    public static claim getClaimAt(Chunk chunk) {
        if (chunk == null) {
            return null;
        }
        return getClaim(chunk.getWorld(), chunk.getX(), chunk.getZ());
    }

    public static boolean isClaimed(Location location) {
        return getClaimAt(location) != null;
    }

    public static List<claim> getClaims(UUID owner) {
        List<claim> result = new ArrayList<>();
        for (claim claim : claims.values()) {
            if (claim.isOwner(owner)) {
                result.add(claim);
            }
        }
        return result;
    }

    public static List<claim> getSortedClaims(UUID owner) {
        List<claim> result = getClaims(owner);
        result.sort(Comparator.comparing(claim::getWorld, String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(claim::getChunkX)
                .thenComparingInt(claim::getChunkZ));
        return result;
    }

    public static int countClaims(UUID owner) {
        return getClaims(owner).size();
    }

    public static List<claim> getAdjacentClaims(World world, int chunkX, int chunkZ) {
        List<claim> result = new ArrayList<>();
        if (world == null) {
            return result;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }

                claim claim = getClaim(world, chunkX + dx, chunkZ + dz);
                if (claim != null) {
                    result.add(claim);
                }
            }
        }
        return result;
    }

    public static claim getReservingClaim(World world, int chunkX, int chunkZ, UUID owner) {
        for (claim claim : getAdjacentClaims(world, chunkX, chunkZ)) {
            if (!claim.getOwner().equals(owner)) {
                return claim;
            }
        }
        return null;
    }

    public static List<claim> getProtectingClaims(Location location) {
        List<claim> result = new ArrayList<>();

        if (location == null || location.getWorld() == null) {
            return result;
        }

        claim current = getClaimAt(location);
        if (current != null) {
            result.add(current);
            return result;
        }

        Chunk chunk = location.getChunk();
        return getAdjacentClaims(location.getWorld(), chunk.getX(), chunk.getZ());
    }

    public static boolean canInteract(Player player, claim claim, claimAction action) {
        if (player == null || claim == null || action == null) {
            return true;
        }

        if (claim.isOwner(player.getUniqueId())) {
            return true;
        }

        if (canBypass(player)) {
            return true;
        }

        switch (claim.getLevel(action)) {
            case ALL:
                return true;
            case FRIENDS:
                return claim.isFriend(player.getUniqueId());
            case OFF:
            default:
                return false;
        }
    }

    public static boolean canInteractAt(Player player, Location location, claimAction action) {
        if (player == null || location == null || location.getWorld() == null || action == null) {
            return true;
        }

        if (!isSurvie()) {
            return true;
        }

        for (claim claim : getProtectingClaims(location)) {
            if (!canInteract(player, claim, action)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isAdmin(Player player) {
        try {
            return tags.hasTags(player, tags.TagsList.Admin);
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean canBypass(Player player) {
        try {
            if (!tags.hasTags(player, tags.TagsList.Admin)) {
                return false;
            }
            if (tags.hasTags(player, tags.TagsList.Build)) {
                return true;
            }
            return tags.hasTags(player, tags.TagsList.Builder);
        } catch (IOException e) {
            return false;
        }
    }

    public static int getClaimLimit(Player player) {
        int limit = getConfig().getInt("limits.default", 5);
        try {
            if (tags.hasTags(player, tags.TagsList.Admin)) {
                limit = getConfig().getInt("limits.Admin", -1);
            }

            else if (tags.hasTags(player, tags.TagsList.Soldat)) {
                limit = getConfig().getInt("limits.Soldat", 20);
            }

            else if (tags.hasTags(player, tags.TagsList.Aventurier)) {
                limit = getConfig().getInt("limits.Aventurier", 10);
            }
        } catch (IOException ignored) {
        }
        return limit;
    }

    public static int getLimitForGrade(String grade) {
        int fallback = 5;
        if (grade.equalsIgnoreCase("Aventurier")) {
            fallback = 10;
        } else if (grade.equalsIgnoreCase("Soldat")) {
            fallback = 20;
        } else if (grade.equalsIgnoreCase("Admin")) {
            fallback = -1;
        }
        if (!isSurvie()) {
            return fallback;
        }
        return getConfig().getInt("limits." + grade, fallback);
    }

    public static claim createClaim(Player player) throws IOException {
        if (!isSurvie()) {
            player.sendMessage(textTranslation.claimOnlySurvie(playerLang.getPlayerLang(player)));
            return null;
        }

        Chunk chunk = player.getLocation().getChunk();
        World world = chunk.getWorld();
        if (isProtectedZone(player)) {
            lang.languages lang = playerLang.getPlayerLang(player);
            if (isSpawnWorld(world.getName())) {
                player.sendMessage(textTranslation.claimSpawnDisabled(lang));
            }

            else {
                player.sendMessage(textTranslation.claimProtectedZone(lang));
            }

            return null;
        }

        claim existing = getClaimAt(chunk);
        if (existing != null) {
            player.sendMessage(textTranslation.claimAlreadyClaimed(playerLang.getPlayerLang(player), existing.getOwnerName()));
            return null;
        }

        claim reserving = getReservingClaim(world, chunk.getX(), chunk.getZ(), player.getUniqueId());
        if (reserving != null) {
            player.sendMessage(textTranslation.claimReserved(playerLang.getPlayerLang(player), reserving.getOwnerName()));
            return null;
        }

        int limit = getClaimLimit(player);
        if (limit >= 0 && countClaims(player.getUniqueId()) >= limit) {
            player.sendMessage(textTranslation.claimLimitReached(playerLang.getPlayerLang(player), limit));
            return null;
        }

        int price = getPrice();
        if (!gold.GetHasEnoughGold(player, price)) {
            player.sendMessage(textTranslation.claimNotEnoughGold(playerLang.getPlayerLang(player), price));
            return null;
        }

        try {
            gold.RemoveGold(player, price);
            File file = getDataStorage.claimFile(world.getName(), chunk.getX(), chunk.getZ());
            claim claim = new claim(world.getName(), chunk.getX(), chunk.getZ(), file, player.getUniqueId());
            claim.save();
            claims.put(claim.getKey(), claim);
            player.sendMessage(textTranslation.claimCreated(playerLang.getPlayerLang(player), world.getName(), chunk.getX(), chunk.getZ(), price));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
            return claim;
        } catch (IOException e) {
            player.sendMessage(textTranslation.claimError(playerLang.getPlayerLang(player)));
            return null;
        }
    }

    public static boolean deleteClaim(Player player, claim claim) throws IOException {
        if (!isSurvie()) {
            player.sendMessage(textTranslation.claimOnlySurvie(playerLang.getPlayerLang(player)));
            return false;
        }
        if (claim == null) {
            player.sendMessage(textTranslation.claimNoClaimHere(playerLang.getPlayerLang(player)));
            return false;
        }
        if (!claim.isOwner(player.getUniqueId()) && !isAdmin(player)) {
            player.sendMessage(textTranslation.claimNotOwner(playerLang.getPlayerLang(player)));
            return false;
        }
        if (claim.getFile().exists() && !claim.getFile().delete()) {
            player.sendMessage(textTranslation.claimError(playerLang.getPlayerLang(player)));
            return false;
        }
        claims.remove(claim.getKey());
        player.sendMessage(textTranslation.claimDeleted(playerLang.getPlayerLang(player), claim.getWorld(), claim.getChunkX(), claim.getChunkZ()));
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 0.8f, 1.0f);
        return true;
    }

    public static void sendProtectionMessage(Player player, Location location) throws IOException {
        if (player == null || location == null) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastMessage.get(player.getUniqueId());

        if (last != null && now - last < 1000) {
            return;
        }

        lastMessage.put(player.getUniqueId(), now);
        claim claim = getClaimAt(location);
        String owner = claim != null ? claim.getOwnerName() : "";

        if (owner.isEmpty()) {
            List<claim> adjacent = getProtectingClaims(location);
            if (!adjacent.isEmpty()) {
                owner = adjacent.get(0).getOwnerName();
            }
        }

        player.sendMessage(textTranslation.claimProtected(playerLang.getPlayerLang(player), owner));
    }

    public static void handleClaimEntry(Player player, Location location) {
        if (player == null || location == null || location.getWorld() == null || !isSurvie()) {
            return;
        }

        claim current = getClaimAt(location);
        List<claim> protecting = getProtectingClaims(location);
        claim zone;
        if (current != null) {
            zone = current;
        } else if (!protecting.isEmpty()) {
            zone = protecting.get(0);
        } else {
            zone = null;
        }

        UUID uuid = player.getUniqueId();
        claim previousZone = lastZone.remove(uuid);
        if (zone != null) {
            lastZone.put(uuid, zone);
        }

        if (sameZone(previousZone, zone)) {
            return;
        }

        if (previousZone != null) {
            player.sendMessage(textTranslation.claimLeft(playerLang.getPlayerLang(player), previousZone.getOwnerName()));
        }

        if (zone != null) {
            player.sendMessage(textTranslation.claimEntered(playerLang.getPlayerLang(player), zone.getOwnerName()));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.2f);
        }
    }

    private static boolean sameZone(claim first, claim second) {
        if (first == null && second == null) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        return first.getKey().equals(second.getKey());
    }

    public static Collection<claim> getAllClaims() {
        return claims.values();
    }

    public static String getPlayerName(UUID uuid) {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        return offlinePlayer.getName() != null ? offlinePlayer.getName() : uuid.toString();
    }
}
