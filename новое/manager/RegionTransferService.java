
package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RegionTransferService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        INVALID_OWNER,
        SAME_OWNER,
        NO_PERMISSION,
        TARGET_ALREADY_OWNER,
        STORAGE_ERROR
    }

    private final RegionManager regions;
    private final LimitManager limits;

    public RegionTransferService(
            RegionManager regions,
            LimitManager limits
    ) {
        if (regions == null || limits == null) {
            throw new IllegalArgumentException(
                    "RegionManager и LimitManager обязательны"
            );
        }

        this.regions = regions;
        this.limits = limits;
    }

    public Result transfer(
            UUID actorId,
            UUID regionId,
            UUID newOwnerId,
            String newOwnerGroup
    ) {
        if (actorId == null || newOwnerId == null) {
            return Result.INVALID_OWNER;
        }

        Region region = regions.getRegion(regionId);

        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (!actorId.equals(region.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (actorId.equals(newOwnerId)) {
            return Result.SAME_OWNER;
        }

        if (newOwnerId.equals(region.getOwner())) {
            return Result.TARGET_ALREADY_OWNER;
        }

        List<Region> ownedRegions = new ArrayList<>();

        for (Region existing : regions.getAllRegions()) {
            if (newOwnerId.equals(existing.getOwner())
                    && existing.getType() == region.getType()) {
                ownedRegions.add(existing);
            }
        }

        if (region.getType().name().equals("MAIN")) {
            if (!limits.canCreateMainRegion(
                    newOwnerGroup,
                    newOwnerId,
                    ownedRegions.size()
            )) {
                return Result.INVALID_OWNER;
            }

            if (!limits.canCreateMainVolume(
                    newOwnerGroup,
                    region.getBounds().getVolume()
            )) {
                return Result.INVALID_OWNER;
            }
        }

        if (!regions.transferOwnership(regionId, newOwnerId)) {
            return Result.STORAGE_ERROR;
        }

        return Result.SUCCESS;
    }
}
