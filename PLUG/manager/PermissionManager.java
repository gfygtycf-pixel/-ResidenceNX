package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionRole;

import java.util.UUID;

public final class PermissionManager {

    public boolean isOwner(Region region, UUID player) {
        return region.getOwnerId().equals(player);
    }

    public boolean canManage(Region region, UUID player) {
        RegionRole role = region.getRole(player);

        return role == RegionRole.OWNER
                || role == RegionRole.MODERATOR;
    }

    public boolean canBuild(Region region, UUID player) {
        RegionRole role = region.getRole(player);

        return role == RegionRole.OWNER
                || role == RegionRole.MODERATOR
                || role == RegionRole.MEMBER;
    }

    public boolean canAccess(Region region, UUID player) {
        return region.getRole(player) != RegionRole.VISITOR;
    }

    public boolean isOpAdmin(boolean isOp) {
        return isOp;
    }
}