
package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionBounds;
import me.eldoria.regions.model.RegionType;

import java.util.UUID;

public class RegionValidationService {

    public enum Result {
        SUCCESS,
        INVALID_NAME,
        INVALID_OWNER,
        INVALID_BOUNDS,
        INVALID_SIZE,
        REGION_LIMIT_REACHED,
        VOLUME_LIMIT_REACHED,
        REGION_OVERLAP,
        PARENT_NOT_FOUND,
        PARENT_PERMISSION_DENIED,
        PARENT_WORLD_MISMATCH,
        OUTSIDE_PARENT,
        INVALID_PARENT_TYPE,
        SUBREGIONS_DISABLED,
        REGION_ALREADY_EXISTS
    }

    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 32;

    private final RegionManager regions;
    private final LimitManager limits;

    public RegionValidationService(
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

    public Result validateMainRegion(
            UUID ownerId,
            String name,
            RegionBounds bounds,
            String group
    ) {
        if (ownerId == null) {
            return Result.INVALID_OWNER;
        }

        if (!isValidName(name)) {
            return Result.INVALID_NAME;
        }

        if (bounds == null || bounds.getWorld() == null) {
            return Result.INVALID_BOUNDS;
        }

        if (!isValidDimensions(bounds)) {
            return Result.INVALID_SIZE;
        }

        if (regions.getRegionByName(name) != null) {
            return Result.REGION_ALREADY_EXISTS;
        }

        if (!limits.canCreateMainRegion(
                group,
                ownerId,
                countMainRegions(ownerId)
        )) {
            return Result.REGION_LIMIT_REACHED;
        }

        if (!limits.canCreateMainVolume(
                group,
                bounds.getVolume()
        )) {
            return Result.VOLUME_LIMIT_REACHED;
        }

        for (Region existing : regions.getAllRegions()) {
            if (existing.getBounds().intersects(bounds)) {
                return Result.REGION_OVERLAP;
            }
        }

        return Result.SUCCESS;
    }

    public Result validateSubregion(
            UUID ownerId,
            String name,
            RegionBounds bounds,
            UUID parentId,
            String group
    ) {
        if (ownerId == null) {
            return Result.INVALID_OWNER;
        }

        if (!isValidName(name)) {
            return Result.INVALID_NAME;
        }

        if (bounds == null || bounds.getWorld() == null) {
            return Result.INVALID_BOUNDS;
        }

        if (!isValidDimensions(bounds)) {
            return Result.INVALID_SIZE;
        }

        if (regions.getRegionByName(name) != null) {
            return Result.REGION_ALREADY_EXISTS;
        }

        Region parent = regions.getRegion(parentId);

        if (parent == null) {
            return Result.PARENT_NOT_FOUND;
        }

        if (!ownerId.equals(parent.getOwner())) {
            return Result.PARENT_PERMISSION_DENIED;
        }

        if (parent.getType() != RegionType.MAIN) {
            return Result.INVALID_PARENT_TYPE;
        }

        if (!limits.canCreateSubregions(group)) {
            return Result.SUBREGIONS_DISABLED;
        }

        if (!parent.getBounds().getWorld().equals(
                bounds.getWorld()
        )) {
            return Result.PARENT_WORLD_MISMATCH;
        }

        if (!parent.getBounds().contains(bounds)) {
            return Result.OUTSIDE_PARENT;
        }

        if (!limits.canCreateSubregion(
                group,
                bounds.getVolume()
        )) {
            return Result.VOLUME_LIMIT_REACHED;
        }

        for (Region existing : regions.getAllRegions()) {
            if (existing.getId().equals(parent.getId())) {
                continue;
            }

            if (existing.getBounds().intersects(bounds)) {
                return Result.REGION_OVERLAP;
            }
        }

        return Result.SUCCESS;
    }

    private boolean isValidName(String name) {
        if (name == null) {
            return false;
        }

        String normalized = name.trim();

        if (normalized.length() < MIN_NAME_LENGTH
                || normalized.length() > MAX_NAME_LENGTH) {
            return false;
        }

        return normalized.matches(
                "[a-zA-Zа-яА-ЯёЁ0-9_-]+"
        );
    }

    private boolean isValidDimensions(RegionBounds bounds) {
        return bounds.getWidth() > 0
                && bounds.getHeight() > 0
                && bounds.getLength() > 0
                && bounds.getVolume() > 0;
    }

    private int countMainRegions(UUID ownerId) {
        int count = 0;

        for (Region region : regions.getAllRegions()) {
            if (region.getType() == RegionType.MAIN
                    && ownerId.equals(region.getOwner())) {
                count++;
            }
        }

        return count;
    }
}
