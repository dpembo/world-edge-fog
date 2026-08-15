package uk.globeworks.worldedgefog;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class FogTask implements Runnable {

    private final WorldEdgeFog plugin;

    public FogTask(WorldEdgeFog plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        Map<String, BorderZone> zones = plugin.zonesByWorld();
        Map<UUID, PlayerFogState> states = plugin.playerStates();

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            BorderZone zone = zones.get(player.getWorld().getName());
            UUID uuid = player.getUniqueId();

            if (zone == null) {
                // Not a fogged world - make sure nothing lingers if they
                // just travelled here from one.
                if (states.containsKey(uuid)) {
                    plugin.restorePlayer(player);
                }
                continue;
            }

            Location loc = player.getLocation();
            double edgeDist = zone.distanceToEdge(loc.getX(), loc.getZ());
            double fogFactor = zone.fogFactor(loc.getX(), loc.getZ());

            if (plugin.debugPlayers().contains(uuid)) {
                player.sendActionBar(Component.text(
                        String.format(Locale.ROOT, "edge: %.1f  fog: %.2f", edgeDist, fogFactor),
                        NamedTextColor.GRAY));
            }

            if (fogFactor <= 0.0) {
                if (states.containsKey(uuid)) {
                    plugin.restorePlayer(player);
                }
                continue;
            }

            PlayerFogState state = states.computeIfAbsent(uuid,
                    id -> new PlayerFogState(player.getViewDistance()));

            applyViewDistance(player, zone, state, fogFactor);
            applyEffects(player, state, fogFactor);
        }
    }

    private void applyViewDistance(Player player, BorderZone zone, PlayerFogState state, double fogFactor) {
        int original = state.originalViewDistance();
        int min = Math.min(zone.minViewDistance(), original);
        int target = (int) Math.round(lerp(original, min, fogFactor));

        if (target != player.getViewDistance()) {
            player.setViewDistance(target);
            state.setViewDistanceOverridden(target != original);
        }
    }

    private void applyEffects(Player player, PlayerFogState state, double fogFactor) {
        int duration = plugin.effectDurationTicks();

        boolean wantDarkness = fogFactor >= plugin.darknessThreshold();
        if (wantDarkness) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, duration, 0, true, false, false));
            state.setDarknessApplied(true);
        } else if (state.darknessApplied()) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
            state.setDarknessApplied(false);
        }

        boolean wantBlindness = fogFactor >= plugin.blindnessThreshold();
        if (wantBlindness) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration, 0, true, false, false));
            state.setBlindnessApplied(true);
        } else if (state.blindnessApplied()) {
            player.removePotionEffect(PotionEffectType.BLINDNESS);
            state.setBlindnessApplied(false);
        }
    }

    private static double lerp(double from, double to, double t) {
        return from + (to - from) * t;
    }
}
