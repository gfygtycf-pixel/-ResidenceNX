package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionBounds;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class RegionHierarchyService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        PARENT_NOT_FOUND,
        INVALID_TYPE,
        DIFFERENT_WORLD,
        OUTSIDE_PARENT,
        INTERSECTION,
        CIRCULAR_REFERENCE,
        NO_PERMISSION,
        INVALID_PRIORITY
    }

    private final RegionManager regionManager;

    public RegionHierarchyService(RegionManager regionManager) {
        if (regionManager == null) {
            throw new IllegalArgumentException(
                    "RegionManager не может быть null"
            );
        }

        this.regionManager = regionManager;
    }

    /**
     * Назначает родительский регион.
     * Подрегион должен полностью находиться внутри родителя.
     */
    public Result setParent(
            UUID actorId,
            UUID childId,
            UUID parentId
    ) {
        Region child = regionManager.getRegion(childId);
        Region parent = regionManager.getRegion(parentId);

        if (child == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (parent == null) {
            return Result.PARENT_NOT_FOUND;
        }

        if (actorId == null
                || !actorId.equals(child.getOwner())
                || !actorId.equals(parent.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (child.getType() != RegionType.SUBREGION) {
            return Result.INVALID_TYPE;
        }

        if (child.getId().equals(parent.getId())
                || isDescendant(parent, child.getId())) {
            return Result.CIRCULAR_REFERENCE;
        }

        RegionBounds childBounds = child.getBounds();
        RegionBounds parentBounds = parent.getBounds();

        if (!childBounds.getWorld().equals(parentBounds.getWorld())) {
            return Result.DIFFERENT_WORLD;
        }

        if (!parentBounds.contains(childBounds)) {
            return Result.OUTSIDE_PARENT;
        }

        if (hasConflictingSibling(child, parent)) {
            return Result.INTERSECTION;
        }

        child.setParentId(parent.getId());
        return Result.SUCCESS;
    }

    /**
     * Убирает родителя у подрегиона.
     */
    public Result removeParent(UUID actorId, UUID childId) {
        Region child = regionManager.getRegion(childId);

        if (child == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (actorId == null || !actorId.equals(child.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (child.getType() != RegionType.SUBREGION) {
            return Result.INVALID_TYPE;
        }

        child.setParentId(null);
        return Result.SUCCESS;
    }

    /**
     * Устанавливает приоритет региона.
     */
    public Result setPriority(
            UUID actorId,
            UUID regionId,
            int priority
    ) {
        Region region = regionManager.getRegion(regionId);

        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (actorId == null || !actorId.equals(region.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (priority < 0 || priority > 1000) {
            return Result.INVALID_PRIORITY;
        }

        region.setPriority(priority);
        return Result.SUCCESS;
    }

    /**
     * Возвращает дочерние регионы.
     */
    public List<Region> getChildren(UUID parentId) {
        if (parentId == null) {
            return Collections.emptyList();
        }

        List<Region> result = new ArrayList<>();

        for (Region region : regionManager.getAllRegions()) {
            if (parentId.equals(region.getParentId())) {
                result.add(region);
            }
        }

        return Collections.unmodifiableList(result);
    }

    /**
     * Возвращает цепочку родителей от ближайшего к дальнему.
     */
    public List<Region> getAncestors(Region region) {
        if (region == null) {
            return Collections.emptyList();
        }

        List<Region> result = new ArrayList<>();
        UUID parentId = region.getParentId();

        while (parentId != null) {
            Region parent = regionManager.getRegion(parentId);

            if (parent == null) {
                break;
            }

            result.add(parent);
            parentId = parent.getParentId();

            if (result.size() > 100) {
                break;
            }
        }

        return Collections.unmodifiableList(result);
    }

    /**
     * Получает эффективное значение флага.
     * Сначала проверяется сам регион, затем его родители.
     */
    public boolean getEffectiveFlag(
            Region region,
            RegionFlag flag,
            boolean defaultValue
    ) {
        if (region == null || flag == null) {
            return defaultValue;
        }

        Region current = region;
        int depth = 0;

        while (current != null && depth++ < 100) {
            Boolean value = current.getFlag(flag);

            if (value != null) {
                return value;
            }

            UUID parentId = current.getParentId();

            if (parentId == null) {
                break;
            }

            current = regionManager.getRegion(parentId);
        }

        return defaultValue;
    }

    private boolean isDescendant(Region region, UUID possibleAncestorId) {
        UUID parentId = region.getParentId();
        int depth = 0;

        while (parentId != null && depth++ < 100) {
            if (parentId.equals(possibleAncestorId)) {
                return true;
            }

            Region parent = regionManager.getRegion(parentId);

            if (parent == null) {
                return false;
            }

            parentId = parent.getParentId();
        }

        return false;
    }

    private boolean hasConflictingSibling(
            Region child,
            Region parent
    ) {
        for (Region sibling : getChildren(parent.getId())) {
            if (sibling.getId().equals(child.getId())) {
                continue;
            }

            if (sibling.getBounds().intersects(child.getBounds())) {
                return true;
            }
        }

        return false;
    }
}