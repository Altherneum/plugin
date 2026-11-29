package altherneum.fr.claim;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class claim {
    private final String world;
    private final int chunkX;
    private final int chunkZ;
    private final File file;
    private final UUID owner;
    private final Set<UUID> friends = new HashSet<>();
    private final EnumMap<claimAction, claimLevel> permissions = new EnumMap<>(claimAction.class);

    public claim(String world, int chunkX, int chunkZ, File file, UUID owner) {
        this.world = world;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.file = file;
        this.owner = owner;
        for (claimAction action : claimAction.values()) {
            permissions.put(action, claimLevel.OFF);
        }
    }

    public static claim load(String world, int chunkX, int chunkZ, File file) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        String ownerString = config.getString("owner");
        if (ownerString == null) {
            return null;
        }
        UUID owner;
        try {
            owner = UUID.fromString(ownerString);
        } catch (IllegalArgumentException e) {
            return null;
        }
        claim claim = new claim(world, chunkX, chunkZ, file, owner);
        for (String friend : config.getStringList("friends")) {
            try {
                claim.friends.add(UUID.fromString(friend));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (claimAction action : claimAction.values()) {
            claim.permissions.put(action, claimLevel.fromString(config.getString("permissions." + action.getKey())));
        }
        return claim;
    }

    public void save() throws IOException {
        FileConfiguration config = new YamlConfiguration();
        config.set("owner", owner.toString());
        List<String> friendList = new ArrayList<>();
        for (UUID friend : friends) {
            friendList.add(friend.toString());
        }
        config.set("friends", friendList);
        for (claimAction action : claimAction.values()) {
            config.set("permissions." + action.getKey(), getLevel(action).name());
        }
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        config.save(file);
    }

    public String getWorld() {
        return world;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public File getFile() {
        return file;
    }

    public UUID getOwner() {
        return owner;
    }

    public Set<UUID> getFriends() {
        return friends;
    }

    public boolean isOwner(UUID uuid) {
        return owner.equals(uuid);
    }

    public boolean isFriend(UUID uuid) {
        return friends.contains(uuid);
    }

    public void addFriend(UUID uuid) {
        friends.add(uuid);
    }

    public void removeFriend(UUID uuid) {
        friends.remove(uuid);
    }

    public claimLevel getLevel(claimAction action) {
        return permissions.getOrDefault(action, claimLevel.OFF);
    }

    public void setLevel(claimAction action, claimLevel level) {
        permissions.put(action, level);
    }

    public String getKey() {
        return key(world, chunkX, chunkZ);
    }

    public static String key(String world, int chunkX, int chunkZ) {
        return world + ":" + chunkX + ":" + chunkZ;
    }

    public String getOwnerName() {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(owner);
        return offlinePlayer.getName() != null ? offlinePlayer.getName() : owner.toString();
    }

    public List<OfflinePlayer> getFriendPlayers() {
        List<OfflinePlayer> players = new ArrayList<>();
        for (UUID friend : friends) {
            players.add(Bukkit.getOfflinePlayer(friend));
        }
        return players;
    }

    public String getFriendNames() {
        List<String> names = new ArrayList<>();
        for (UUID friend : friends) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(friend);
            names.add(offlinePlayer.getName() != null ? offlinePlayer.getName() : friend.toString());
        }
        return String.join(", ", names);
    }
}
