package uk.globeworks.worldedgefog;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import uk.globeworks.worldedgefog.command.WorldEdgeFogCommand;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class WorldEdgeFog extends JavaPlugin {

    private final Map<String, BorderZone> zonesByWorld = new HashMap<>();
    private final Map<UUID, PlayerFogState> playerStates = new HashMap<>();
    private final Set<UUID> debugPlayers = new HashSet<>();

    private int checkIntervalTicks;
    private double darknessThreshold;
    private double blindnessThreshold;
    private int effectDurationTicks;

    private FogTask fogTask;
    private int taskId = -1;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();

        String logo = "";
        logo += """

        ┌──────────────┐
        │▓▓▓▓▓▒▒▒░░░   │  World
        │▓▓▓▒▒▒░░      │  Edge
        │▒▒▒░░         │  Fog
        │░░            │  (c)2026 pembo.co.uk
        └──────────────┘
        """;
        fogTask = new FogTask(this);
        taskId = Bukkit.getScheduler().runTaskTimer(this, fogTask, checkIntervalTicks, checkIntervalTicks).getTaskId();

        WorldEdgeFogCommand executor = new WorldEdgeFogCommand(this);
        getCommand("worldedgefog").setExecutor(executor);
        getCommand("worldedgefog").setTabCompleter(executor);
        getLogger().info(logo);
        getLogger().info("WorldEdgeFog " + getDescription().getVersion() + " enabled, watching " + zonesByWorld.size() + " world(s).");
    }

    @Override
    public void onDisable() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        // Restore anything we changed so a disable/reload doesn't leave
        // players stuck with a shrunk view distance or lingering effects.
        for (Player player : Bukkit.getOnlinePlayers()) {
            restorePlayer(player);
        }
        playerStates.clear();
        debugPlayers.clear();
    }

    public void reload() {
        reloadConfig();
        // Restore everyone before rebuilding zones, in case bounds changed.
        for (Player player : Bukkit.getOnlinePlayers()) {
            restorePlayer(player);
        }
        playerStates.clear();
        loadConfigValues();
    }

    private void loadConfigValues() {
        zonesByWorld.clear();

        ConfigurationSection worlds = getConfig().getConfigurationSection("worlds");
        if (worlds != null) {
            for (String worldName : worlds.getKeys(false)) {
                ConfigurationSection w = worlds.getConfigurationSection(worldName);
                if (w == null) continue;
                BorderZone zone = new BorderZone(
                        w.getDouble("min-x"),
                        w.getDouble("max-x"),
                        w.getDouble("min-z"),
                        w.getDouble("max-z"),
                        w.getDouble("fade-start-distance", 250),
                        w.getDouble("fade-full-distance", 30),
                        w.getInt("min-view-distance", 2)
                );
                zonesByWorld.put(worldName, zone);
            }
        }

        checkIntervalTicks = Math.max(1, getConfig().getInt("settings.check-interval-ticks", 10));
        darknessThreshold = getConfig().getDouble("settings.darkness-threshold", 0.25);
        blindnessThreshold = getConfig().getDouble("settings.blindness-threshold", 0.85);
        effectDurationTicks = Math.max(checkIntervalTicks + 5, getConfig().getInt("settings.effect-duration-ticks", 30));
    }

    /** Clears any view-distance override and potion effects we may have applied. */
    public void restorePlayer(Player player) {
        PlayerFogState state = playerStates.get(player.getUniqueId());
        if (state == null) {
            return;
        }
        if (state.viewDistanceOverridden()) {
            player.setViewDistance(state.originalViewDistance());
        }
        if (state.darknessApplied()) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }
        if (state.blindnessApplied()) {
            player.removePotionEffect(PotionEffectType.BLINDNESS);
        }
        playerStates.remove(player.getUniqueId());
    }

    public Map<String, BorderZone> zonesByWorld() {
        return zonesByWorld;
    }

    public Map<UUID, PlayerFogState> playerStates() {
        return playerStates;
    }

    public Set<UUID> debugPlayers() {
        return debugPlayers;
    }

    public double darknessThreshold() {
        return darknessThreshold;
    }

    public double blindnessThreshold() {
        return blindnessThreshold;
    }

    public int effectDurationTicks() {
        return effectDurationTicks;
    }
}
