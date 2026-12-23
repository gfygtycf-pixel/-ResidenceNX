package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionRole;

import java.util.UUID;

public class RegionAccessManager {

    public boolean isOwner(Region region, UUID playerId) {
        return region != null
                && playerId != null
                && playerId.equals(region.getOwner());
    }

    public RegionRole getRole(Region region, UUID playerId) {
        if (region == null || playerId == null) {
            return RegionRole.VISITOR;
        }

        return region.getRole(playerId);
    }

    public boolean canBuild(Region region, UUID playerId) {
        RegionRole role = getRole(region, playerId);

        return role == RegionRole.OWNER
                || role == RegionRole.MODERATOR
                || role == RegionRole.MEMBER;
    }

    public boolean canInteract(Region region, UUID playerId) {
        RegionRole role = getRole(region, playerId);

        return role == RegionRole.OWNER
                || role == RegionRole.MODERATOR
                || role == RegionRole.MEMBER;
    }

    public boolean canManageMembers(Region region, UUID playerId) {
        RegionRole role = getRole(region, playerId);

        return role == RegionRole.OWNER
                || role == RegionRole.MODERATOR;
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

    public boolean canManageRegion(
            Region region,
            UUID playerId
    ) {
        return isOwner(region, playerId)
                || getRole(region, playerId) == RegionRole.MODERATOR;
    }

    public boolean canEnter(Region region, UUID playerId) {
        return region != null && playerId != null;
    }
}