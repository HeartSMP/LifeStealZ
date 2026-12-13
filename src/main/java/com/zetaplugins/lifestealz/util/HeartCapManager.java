package com.zetaplugins.lifestealz.util;

import com.zetaplugins.lifestealz.LifeStealZ;
import com.zetaplugins.lifestealz.storage.PlayerData;
import com.zetaplugins.lifestealz.util.customitems.CustomItemManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class HeartCapManager {
    private HeartCapManager() {}

    /**
     * HeartSMP: players above their heart limit (e.g. after the limit was lowered or a rank expired)
     * are set back to the limit and get the extra hearts as heart items.
     */
    public static void capToLimit(LifeStealZ plugin, Player player, PlayerData playerData) {
        if (!plugin.getConfig().getBoolean("capHeartsOnJoin", false)) return;
        final double maxHp = MaxHeartsManager.getMaxHearts(player, plugin.getConfig());
        final double currentHp = playerData.getMaxHealth();
        if (maxHp <= 0 || currentHp <= maxHp) return;

        final int extraHearts = (int) Math.floor((currentHp - maxHp) / 2.0);
        playerData.setMaxHealth(maxHp);
        plugin.getStorage().save(playerData);

        if (extraHearts > 0) {
            ItemStack hearts = CustomItemManager.createHeart();
            hearts.setAmount(extraHearts);
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(hearts);
            for (ItemStack item : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), item);
            }
        }

        plugin.getLogger().info("Capped " + player.getName() + " from " + (currentHp / 2) + " to " + (maxHp / 2)
                + " hearts, gave " + extraHearts + " heart items");
        player.sendMessage(MessageUtils.getAndFormatMsg(true, "heartsCappedOnJoin",
                "&7The heart limit is now &c%max% &7hearts. You got &c%amount% &7heart items back for the extra hearts.",
                new MessageUtils.Replaceable("%max%", Integer.toString((int) (maxHp / 2))),
                new MessageUtils.Replaceable("%amount%", Integer.toString(extraHearts))));
    }

}
