package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionRole;

import java.util.UUID;

public class RegionAccessService {

    private final RegionManager regions;

    public RegionAccessService(RegionManager regions) {
        if (regions == null) {
            throw new IllegalArgumentException(
                    "RegionManager не может быть null"
            );
        }

        this.regions = regions;
    }

    public Region getRegionAt(String world, int x, int y, int z) {
        if (world == null) {
            return null;
        }

        return regions.getRegionAt(world, x, y, z);
    }

    public RegionRole getRole(Region region, UUID playerId) {
        if (region == null || playerId == null) {
            return RegionRole.VISITOR;
        }

        return region.getRole(playerId);
    }

    public boolean isOwner(Region region, UUID playerId) {
        return region != null
                && playerId != null
                && playerId.equals(region.getOwner());
    }

    public boolean isModerator(Region region, UUID playerId) {
        return getRole(region, playerId) == RegionRole.MODERATOR;
    }

    public boolean isMember(Region region, UUID playerId) {
        RegionRole role = getRole(region, playerId);

        return role == RegionRole.MEMBER
                || role == RegionRole.MODERATOR
                || role == RegionRole.OWNER;
    }

    public boolean canBuild(Region region, UUID playerId) {
        if (region == null) {
            return true;
        }

        if (isOwner(region, playerId)) {
            return true;
        }

        if (isMember(region, playerId)) {
            return flag(region, RegionFlag.BUILD, true);
        }

        return flag(region, RegionFlag.BUILD, false);
    }

    public boolean canBreak(Region region, UUID playerId) {
        if (region == null) {
            return true;
        }

        if (isOwner(region, playerId)) {
            return true;
        }

        return isMember(region, playerId)
                && flag(region, RegionFlag.BREAK, true);
    }

    public boolean canOpenContainers(Region region, UUID playerId) {
        if (region == null) {
            return true;
        }

        if (isOwner(region, playerId)) {
            return true;
        }

        return isMember(region, playerId)
                && flag(region, RegionFlag.CONTAINER, true);
    }

    public boolean canInteract(Region region, UUID playerId) {
        if (region == null) {
            return true;
        }

        if (isOwner(region, playerId)) {
            return true;
        }

        return isMember(region, playerId)
                && flag(region, RegionFlag.INTERACT, true);
    }

    public boolean canPvP(Region region) {
        return region == null
                || flag(region, RegionFlag.PVP, false);
    }

    public boolean canExplode(Region region) {
        return region == null
                || flag(region, RegionFlag.EXPLOSION, false);
    }

    public boolean canSpreadFire(Region region) {
        return region == null
                || flag(region, RegionFlag.FIRE, false);
    }

    public boolean canSpawnMobs(Region region) {
        return region == null
                || flag(region, RegionFlag.MOB_SPAWN, true);
    }

    public boolean canMobDamage(Region region) {
        return region == null
                || flag(region, RegionFlag.MOB_DAMAGE, true);
    }

    public boolean canDropItems(Region region, UUID playerId) {
        if (region == null || isOwner(region, playerId)) {
            return true;
        }

        return flag(region, RegionFlag.ITEM_DROP, true);
    }

    public boolean canLiquidFlow(Region region) {
        return region == null
                || flag(region, RegionFlag.LIQUID_FLOW, false);
    }

    public boolean canUseRedstone(Region region, UUID playerId) {
        if (region == null || isOwner(region, playerId)) {
            return true;
        }

        return isMember(region, playerId)
                && flag(region, RegionFlag.REDSTONE, true);
    }

    public boolean canManageMembers(Region region, UUID playerId) {
        return isOwner(region, playerId);
    }

    public boolean canManageFlags(Region region, UUID playerId) {
        return isOwner(region, playerId);
    }

    public boolean canDelete(Region region, UUID playerId) {
        return isOwner(region, playerId);
    }

    public boolean canTransfer(Region region, UUID playerId) {
        return isOwner(region, playerId);
    }

    private boolean flag(
            Region region,
            RegionFlag flag,
            boolean defaultValue
    ) {
        Boolean value = region.getFlag(flag);
        return value == null ? defaultValue : value;
    }
}