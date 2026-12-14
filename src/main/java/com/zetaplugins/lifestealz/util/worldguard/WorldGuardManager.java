package com.zetaplugins.lifestealz.util.worldguard;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import org.bukkit.entity.Player;
import com.zetaplugins.lifestealz.LifeStealZ;

public final class WorldGuardManager {
    private StateFlag HEARTLOSS_FLAG;

    public WorldGuardManager() {
        registerFlags();
    }

    private void registerFlags() {
        StateFlag heartLossFlag = new HeartLossFlag();
        try {
            WorldGuard.getInstance().getFlagRegistry().register(heartLossFlag);
            HEARTLOSS_FLAG = heartLossFlag;
        } catch (RuntimeException e) {
            // HeartSMP: on a plugin reload the registry is locked or already has the flag, reuse it
            com.sk89q.worldguard.protection.flags.Flag<?> existing = WorldGuard.getInstance().getFlagRegistry().get(heartLossFlag.getName());
            if (!(existing instanceof StateFlag)) throw e;
            HEARTLOSS_FLAG = (StateFlag) existing;
        }
    }

    public StateFlag getHeartLossFlag() {
        return HEARTLOSS_FLAG;
    }

    public static boolean checkHeartLossFlag(Player player) {
        WorldGuardManager worldGuardManager = LifeStealZ.getInstance().getWorldGuardManager();

        if (worldGuardManager == null) return false;

        com.sk89q.worldguard.LocalPlayer localPlayer = com.sk89q.worldguard.bukkit.WorldGuardPlugin.inst().wrapPlayer(player);
        com.sk89q.worldedit.util.Location loc = com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(player.getLocation());
        com.sk89q.worldguard.protection.regions.RegionContainer container = com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getRegionContainer();
        com.sk89q.worldguard.protection.regions.RegionQuery query = container.createQuery();

        com.sk89q.worldguard.protection.ApplicableRegionSet set = query.getApplicableRegions(loc);

        return set.testState(localPlayer, worldGuardManager.getHeartLossFlag());
    }
}
