package me.eldoria.regions.protection;

import me.eldoria.regions.manager.PermissionManager;
import me.eldoria.regions.manager.RegionManager;
import me.eldoria.regions.model.*;

import java.util.List;
import java.util.UUID;

public final class ProtectionService {

    private final RegionManager regions;
    private final PermissionManager permissions;

    public ProtectionService(
            RegionManager regions,
            PermissionManager permissions) {
        this.regions = regions;
        this.permissions = permissions;
    }

    public boolean isAllowed(
            String world,
            int x, int y, int z,
            UUID player,
            RegionFlag flag,
            boolean isOp) {

        if (isOp) return true;

        List<Region> found = regions.getAt(world, x, y, z);

        if (found.isEmpty()) return true;

        Region selected = found.get(0);

        RegionRole role = selected.getRole(player);

        if (role == RegionRole.OWNER
                || role == RegionRole.MODERATOR
                || role == RegionRole.MEMBER) {
            return true;
        }

        Boolean value = resolveFlag(selected, flag);

        return value == null || value;
    }

    private Boolean resolveFlag(Region region, RegionFlag flag) {
        Boolean value = region.getFlag(flag);

        if (value != null) return value;

        if (region.getParentId() == null) return null;

        Region parent = regions.getRegion(region.getParentId());

        if (parent == null) return null;

        return resolveFlag(parent, flag);
    }
}