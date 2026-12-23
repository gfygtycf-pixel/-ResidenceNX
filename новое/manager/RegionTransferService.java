package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class RegionTransferService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        NOT_OWNER,
        INVALID_NEW_OWNER,
        INVALID_GROUP,
        INVALID_REGION_TYPE,
        INVALID_HIERARCHY,
        MAIN_REGION_LIMIT,
        MAIN_REGION_VOLUME_LIMIT,
        SUBREGIONS_NOT_ALLOWED,
        SUBREGION_VOLUME_LIMIT
    }

    private final RegionManager regions;
    private final LimitManager limits;

    public RegionTransferService(
            RegionManager regions,
            LimitManager limits
    ) {
        if (regions == null || limits == null) {
            throw new IllegalArgumentException(
                    "RegionManager и LimitManager не могут быть null"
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
        if (actorId == null || regionId == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (newOwnerId == null || newOwnerId.equals(actorId)) {
            return Result.INVALID_NEW_OWNER;
        }

        if (newOwnerGroup == null || newOwnerGroup.isBlank()) {
            return Result.INVALID_GROUP;
        }

        Region root = regions.getRegion(regionId);

        if (root == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (!actorId.equals(root.getOwner())) {
            return Result.NOT_OWNER;
        }

        /*
         * Передаём только главный регион целиком.
         * Его дочерние регионы переходят новому владельцу вместе с ним.
         */
        if (root.getType() != RegionType.MAIN) {
            return Result.INVALID_REGION_TYPE;
        }

        List<Region> hierarchy = collectHierarchy(root);

        if (hierarchy.isEmpty()) {
            return Result.INVALID_HIERARCHY;
        }

        /*
         * Проверяем целостность и владельца каждого региона.
         */
        for (Region region : hierarchy) {
            if (region == null) {
                return Result.INVALID_HIERARCHY;
            }

            if (!actorId.equals(region.getOwner())) {
                return Result.INVALID_HIERARCHY;
            }

            if (region != root &&
                    region.getType() != RegionType.SUBREGION) {
                return Result.INVALID_HIERARCHY;
            }
        }

        /*
         * Считаем уже существующие главные регионы нового владельца.
         */
        int currentMainRegions = 0;

        for (Region region : regions.getOwnerRegions(newOwnerId)) {
            if (region.getType() == RegionType.MAIN) {
                currentMainRegions++;
            }
        }

        /*
         * Проверяем лимит главных регионов.
         */
        if (!limits.canCreateMainRegion(
                newOwnerGroup,
                newOwnerId,
                currentMainRegions
        )) {
            return Result.MAIN_REGION_LIMIT;
        }

        /*
         * Проверяем допустимый объём главного региона.
         */
        if (!limits.canCreateMainVolume(
                newOwnerGroup,
                root.getBounds().getVolume()
        )) {
            return Result.MAIN_REGION_VOLUME_LIMIT;
        }

        /*
         * Проверяем возможность владения подрегионами.
         */
        boolean hasSubregions = hierarchy.size() > 1;

        if (hasSubregions &&
                !limits.canCreateSubregions(newOwnerGroup)) {
            return Result.SUBREGIONS_NOT_ALLOWED;
        }

        /*
         * Проверяем объём каждого подрегиона.
         */
        for (Region region : hierarchy) {
            if (region == root) {
                continue;
            }

            if (!limits.canCreateSubregion(
                    newOwnerGroup,
                    region.getBounds().getVolume()
            )) {
                return Result.SUBREGION_VOLUME_LIMIT;
            }
        }

        /*
         * Все проверки пройдены.
         * Меняем владельца всей иерархии.
         */
        for (Region region : hierarchy) {
            region.setOwner(newOwnerId);
        }

        regions.save();

        return Result.SUCCESS;
    }

    private List<Region> collectHierarchy(Region root) {
        List<Region> result = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();

        collectChildren(root, result, visited);

        return result;
    }

    private void collectChildren(
            Region region,
            List<Region> result,
            Set<UUID> visited
    ) {
        if (region == null || region.getId() == null) {
            return;
        }

        if (!visited.add(region.getId())) {
            return;
        }

        result.add(region);

        for (Region child : regions.getChildren(region.getId())) {
            collectChildren(child, result, visited);
        }
    }
}