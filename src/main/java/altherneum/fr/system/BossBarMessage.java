package altherneum.fr.system;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import altherneum.fr.main.main;
import altherneum.fr.system.getDataStorage;
import altherneum.fr.text.textTranslation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class BossBarMessage implements Listener {
    private static final JavaPlugin plugin = main.getPlugin(main.class);

    // Une seule tâche et une seule boss bar par joueur, indexées par UUID
    private static final Map<UUID, BukkitTask> tasks = new HashMap<>();
    private static final Map<UUID, BossBar> bars = new HashMap<>();

    // Durée d'affichage d'un des 4 écrans (5 secondes)
    private static final int DURATION = 5 * 20;

    public static JavaPlugin getPlugin() {
        return plugin;
    }

    @EventHandler
    public void onPlayerJoinStartBar(PlayerJoinEvent e) throws IOException {
        sendBossBar(e.getPlayer());
    }

    @EventHandler
    public void onPlayerQuitStopBar(PlayerQuitEvent e) {
        stopBossBar(e.getPlayer());
    }

    public static NamespacedKey getKeyAsNameSpaced(Player player) {
        return new NamespacedKey(getPlugin(), player.getUniqueId().toString());
    }

    /**
     * Supprime les anciennes boss bars persistantes (clé = UUID du joueur).
     * Ces bars étaient enregistrées dans le level.dat et pouvaient réapparaître
     * figées après un redémarrage ou un rechargement du plugin.
     */
    public static void cleanupLegacyBars() {
        List<KeyedBossBar> legacyBars = new ArrayList<>();
        Iterator<KeyedBossBar> iterator = Bukkit.getBossBars();
        while (iterator.hasNext()) {
            KeyedBossBar bossBar = iterator.next();
            if (isLegacyKey(bossBar.getKey())) {
                legacyBars.add(bossBar);
            }
        }
        for (KeyedBossBar bossBar : legacyBars) {
            bossBar.removeAll();
            bossBar.setVisible(false);
            Bukkit.removeBossBar(bossBar.getKey());
        }
    }

    /**
     * Démarre la boss bar de tous les joueurs déjà en ligne.
     * Utile après un /reload, car PlayerJoinEvent ne se déclenche pas à nouveau.
     */
    public static void startOnlinePlayers() throws IOException {
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendBossBar(player);
        }
    }

    /**
     * Annule toutes les tâches et retire toutes les boss bars (arrêt du plugin).
     */
    public static void stopAll() {
        for (BukkitTask task : new ArrayList<>(tasks.values())) {
            task.cancel();
        }
        tasks.clear();
        for (BossBar bossBar : new ArrayList<>(bars.values())) {
            bossBar.removeAll();
            bossBar.setVisible(false);
        }
        bars.clear();
        cleanupLegacyBars();
    }

    public static void sendBossBar(Player player) throws IOException {
        // Paramètre du joueur : la boss bar est affichée par défaut, sauf si elle est masquée
        if (playerHasBossBarHidden(player)) {
            return;
        }

        // Idempotent : si une bar ou une tâche existe déjà pour ce joueur, on la nettoie
        stopBossBar(player);

        // Nettoyage d'une éventuelle bar persistante laissée par une ancienne version
        removeLegacyBar(player);

        //stop si le joueur n'est pas en ligne
        if (!player.isOnline()) {
            return;
        }

        UUID playerId = player.getUniqueId();
        BossBar bossBar = Bukkit.createBossBar(title(player, 0), BarColor.WHITE, BarStyle.SOLID);
        bossBar.setProgress(1);
        bossBar.setVisible(true);
        bossBar.addPlayer(player);
        bars.put(playerId, bossBar);

        BukkitTask task = new BukkitRunnable() {
            int value = 0;
            int remainDuration = DURATION;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    stopBossBar(player);
                    return;
                }

                // Changement d'écran à la fin du cycle
                if (remainDuration <= 0) {
                    value = (value + 1) % 4;
                    remainDuration = DURATION;
                    bossBar.setTitle(title(player, value));
                }

                // Les golds sont mis à jour en temps réel pendant leur écran
                if (value == 0) {
                    bossBar.setTitle(title(player, value));
                }

                bossBar.setProgress((double) remainDuration / DURATION);
                remainDuration--;
            }
        }.runTaskTimer(plugin, 0, 1);

        tasks.put(playerId, task);
    }

    /**
     * Affiche ou masque la boss bar pour un joueur.
     * La valeur est sauvegardée dans le fichier du joueur (playerFile.yml), comme
     * pour les autres paramètres persistés : "bossBar" à true masque la bar,
     * une valeur absente (null) l'affiche.
     */
    public static void toggleBossBar(Player player) throws IOException {
        File file = getDataStorage.playerFile(player);
        FileConfiguration fileConfiguration = YamlConfiguration.loadConfiguration(file);
        boolean isHidden = playerHasBossBarHidden(player);

        if (isHidden) {
            // Passage en affiché : retire la valeur pour revenir au comportement par défaut
            fileConfiguration.set("bossBar", null);
            fileConfiguration.save(file);
            sendBossBar(player);
        } else {
            // Passage en caché : retire immédiatement la bar visible
            stopBossBar(player);
            fileConfiguration.set("bossBar", true);
            fileConfiguration.save(file);
        }
    }

    /**
     * Vérifie si la boss bar est masquée pour un joueur (false par défaut)
     */
    public static boolean playerHasBossBarHidden(Player player) throws IOException {
        return getDataStorage.playerFileConfiguration(player).getBoolean("bossBar", false);
    }


    public static void stopBossBar(Player player) {
        UUID playerId = player.getUniqueId();

        BukkitTask task = tasks.remove(playerId);
        if (task != null) {
            task.cancel();
        }

        BossBar bossBar = bars.remove(playerId);
        if (bossBar != null) {
            bossBar.removeAll();
            bossBar.setVisible(false);
        }

        removeLegacyBar(player);
    }

    private static void removeLegacyBar(Player player) {
        NamespacedKey key = getKeyAsNameSpaced(player);
        KeyedBossBar legacyBar = Bukkit.getBossBar(key);
        if (legacyBar != null) {
            legacyBar.removeAll();
            legacyBar.setVisible(false);
            Bukkit.removeBossBar(key);
        }
    }

    private static boolean isLegacyKey(NamespacedKey key) {
        if (key == null) {
            return false;
        }
        String namespace = getPlugin().getName().toLowerCase(Locale.ROOT);
        if (!key.getNamespace().equals(namespace)) {
            return false;
        }
        try {
            UUID.fromString(key.getKey());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String title(Player player, int value) {
        if (value == 0) {
            return "§6Gold §f: §2§l" + gold.GetGoldFormat(player);
        } else if (value == 1) {
            return ""; //Logo //Resource pack
        } else if (value == 2) {
            return "§f§lJoueurs en ligne §r: §2" + Bukkit.getOnlinePlayers().size() + " §f/ §4" + Bukkit.getMaxPlayers();
        } else {
            return "§4§l" + ServerBootFile.getServerType() + "§7.§f" + textTranslation.ServerName() + textTranslation.ServerTLD();
        }
    }
}
