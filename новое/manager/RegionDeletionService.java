
package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class RegionDeletionService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        NO_PERMISSION,
        INVALID_ACTOR,
        STORAGE_ERROR
    }

    public enum ChildHandling {
        DELETE_CHILDREN,
        REJECT_IF_HAS_CHILDREN
    }

    public static class DeletionResult {
        private final Result result;
        private final int deletedRegions;

        public DeletionResult(Result result, int deletedRegions) {
            this.result = result;
            this.deletedRegions = deletedRegions;
        }

        public Result getResult() {
            return result;
        }

        public int getDeletedRegions() {
            return deletedRegions;
        }

        public boolean isSuccess() {
            return result == Result.SUCCESS;
        }
    }

    private final RegionManager regions;

    public RegionDeletionService(RegionManager regions) {
        if (regions == null) {
            throw new IllegalArgumentException(
                    "RegionManager не может быть null"
            );
        }

        this.regions = regions;
    }

    public DeletionResult delete(
            UUID actorId,
            UUID regionId,
            ChildHandling handling
    ) {
        if (actorId == null) {
            return result(Result.INVALID_ACTOR, 0);
        }

        Region region = regions.getRegion(regionId);

        if (region == null) {
            return result(Result.REGION_NOT_FOUND, 0);
        }

        if (!actorId.equals(region.getOwner())) {
            return result(Result.NO_PERMISSION, 0);
        }

        if (handling == null) {
            handling = ChildHandling.REJECT_IF_HAS_CHILDREN;
        }

        List<Region> children = getAllDescendants(regionId);

        if (!children.isEmpty()
                && handling == ChildHandling.REJECT_IF_HAS_CHILDREN) {
            return result(Result.NO_PERMISSION, 0);
        }

        int deleted = 0;

        // Сначала удаляем самые глубокие дочерние регионы.
        Collections.reverse(children);

        for (Region child : children) {
            if (regions.removeRegion(child.getId())) {
                deleted++;
            }
        }

        if (regions.removeRegion(regionId)) {
            deleted++;
        }

        return result(
                deleted > 0 ? Result.SUCCESS : Result.REGION_NOT_FOUND,
                deleted
        );
    }

    public DeletionResult deleteOwnedRegion(
            UUID actorId,
            UUID regionId
    ) {
        return delete(
                actorId,
                regionId,
                ChildHandling.DELETE_CHILDREN
        );
    }

    public List<Region> getAllDescendants(UUID parentId) {
        if (parentId == null) {
            return Collections.emptyList();
        }

        List<Region> result = new ArrayList<>();
        collectDescendants(parentId, result);
        return Collections.unmodifiableList(result);
    }

    private void collectDescendants(
            UUID parentId,
            List<Region> result
    ) {
        for (Region region : regions.getAllRegions()) {
            if (parentId.equals(region.getParentId())) {
                result.add(region);
                collectDescendants(region.getId(), result);
            }
        }
    }

    private DeletionResult result(Result result, int deleted) {
        return new DeletionResult(result, deleted);
    }
}
