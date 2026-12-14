package com.zetaplugins.lifestealz.util;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

/**
 * Utility class to manage the maximum number of hearts a player can have.
 */
public final class MaxHeartsManager {
    private MaxHeartsManager() {}

    /**
     * Returns the maximum number of hearts a player can have.
     * @param player the player to check
     * @param config the LifeStealZ main configuration
     * @return the maximum number of hearts the player can have
     */
    public static double getMaxHearts(Player player, FileConfiguration config) {
        final double configMaxHearts = config.getInt("maxHearts") * 2;

        int highestFound = -1;

        for (PermissionAttachmentInfo permInfo : player.getEffectivePermissions()) {
            String perm = permInfo.getPermission();
            if (perm.startsWith("lifestealz.maxhearts.")) {
                try {
                    String numberPart = perm.substring("lifestealz.maxhearts.".length());
                    int hearts = Integer.parseInt(numberPart) * 2;
                    if (hearts > highestFound) highestFound = hearts;
                } catch (NumberFormatException ignored) {}
            }
        }

        return highestFound == -1 ? configMaxHearts : highestFound;
    }

    /**
     * HeartSMP: natural death heart loss chance in percent. The lowest
     * lifestealz.naturaldeathchance.<n> permission wins, else the config value.
     */
    public static double getNaturalDeathChance(Player player, FileConfiguration config) {
        double chance = config.getDouble("naturalDeathLossChance", 100.0);
        for (PermissionAttachmentInfo permInfo : player.getEffectivePermissions()) {
            if (!permInfo.getValue()) continue;
            String perm = permInfo.getPermission();
            if (perm.startsWith("lifestealz.naturaldeathchance.")) {
                try {
                    double c = Double.parseDouble(perm.substring("lifestealz.naturaldeathchance.".length()));
                    if (c < chance) chance = c;
                } catch (NumberFormatException ignored) {}
            }
        }
        return chance;
    }

    /** HeartSMP: true when a higher rank would give this player more max hearts. */
    public static boolean canRankUpForHearts(Player player, FileConfiguration config) {
        int top = config.getInt("rankHints.maxHearts", 0);
        return top > 0 && getMaxHearts(player, config) < top * 2;
    }

    /** HeartSMP: true when a higher rank would give this player a lower natural death chance. */
    public static boolean canRankUpForNaturalDeath(Player player, FileConfiguration config) {
        double best = config.getDouble("rankHints.naturalDeathChance", -1);
        return best >= 0 && getNaturalDeathChance(player, config) > best;
    }
}
