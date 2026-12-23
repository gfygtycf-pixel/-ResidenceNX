package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionRole;

import java.util.UUID;

public class RegionAccessService {

    private final RegionManager regions;
    private final RegionAccessManager access;
    private final RegionHierarchyService hierarchy;

    public RegionAccessService(
            RegionManager regions,
            RegionAccessManager access,
            RegionHierarchyService hierarchy
    ) {
        if (regions == null || access == null || hierarchy == null) {
            throw new IllegalArgumentException(
                    "Сервисы доступа не могут быть null"
            );
        }

        this.regions = regions;
        this.access = access;
        this.hierarchy = hierarchy;
    }

    public Region getRegionAt(String world, int x, int y, int z) {
        return regions.getAt(world, x, y, z);
    }

    public boolean canBuild(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.BUILD);
    }

    public boolean canBreak(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.BREAK);
    }

    public boolean canInteract(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.INTERACT);
    }

    public boolean canOpenContainer(
            UUID playerId,
            String world,
            int x,
            int y,
            int z
    ) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.CONTAINER);
    }

    public boolean canPvP(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.PVP);
    }

    public boolean canExplode(String world, int x, int y, int z) {
        return checkFlag(null, world, x, y, z, RegionFlag.EXPLOSION);
    }

    public boolean canSpreadFire(String world, int x, int y, int z) {
        return checkFlag(null, world, x, y, z, RegionFlag.FIRE);
    }

    public boolean canFlowLiquid(String world, int x, int y, int z) {
        return checkFlag(null, world, x, y, z, RegionFlag.LIQUID_FLOW);
    }

    public boolean canSpawnMob(String world, int x, int y, int z) {
        return checkFlag(null, world, x, y, z, RegionFlag.MOB_SPAWN);
    }

    public boolean canDamageMob(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.MOB_DAMAGE);
    }

    public boolean canDropItem(UUID playerId, String world, int x, int y, int z) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.ITEM_DROP);
    }

    public boolean canUseRedstone(
            UUID playerId,
            String world,
            int x,
            int y,
            int z
    ) {
        return checkFlag(playerId, world, x, y, z, RegionFlag.REDSTONE);
    }

    public boolean canManageMembers(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);
        return region != null && access.canManageMembers(playerId, region);
    }

    public boolean canManageFlags(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);
        return region != null && access.canManageFlags(playerId, region);
    }

    public boolean canDelete(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);
        return region != null && access.canDelete(playerId, region);
    }

    public boolean canTransfer(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);
        return region != null && access.canTransfer(playerId, region);
    }

    public boolean canEnter(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);
        return region != null && access.canEnter(playerId, region);
    }

    public RegionRole getRole(UUID playerId, UUID regionId) {
        Region region = getRegion(regionId);

        if (region == null || playerId == null) {
            return null;
        }

        return access.getRole(playerId, region);
    }

    private boolean checkFlag(
            UUID playerId,
            String world,
            int x,
            int y,
            int z,
            RegionFlag flag
    ) {
        if (world == null || flag == null) {
            return false;
        }

        Region region = regions.getAt(world, x, y, z);

        // Вне регионов действие разрешено.
        if (region == null) {
            return true;
        }

        // Владелец и участники получают доступ через роль.
        if (playerId != null) {
            RegionRole role = access.getRole(playerId, region);

            if (role == RegionRole.OWNER ||
                    role == RegionRole.MODERATOR ||
                    role == RegionRole.MEMBER) {
                return true;
            }
        }

        // Для остальных учитываем наследование флагов.
        return hierarchy.getEffectiveFlag(region.getId(), flag);
    }

    private Region getRegion(UUID regionId) {
        if (regionId == null) {
            return null;
        }

        return regions.getRegion(regionId);
    }
}