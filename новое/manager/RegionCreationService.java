
package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionBounds;
import me.eldoria.regions.model.RegionType;

import java.util.UUID;

public class RegionCreationService {

    public enum Result {
        SUCCESS,
        INVALID_OWNER,
        INVALID_TYPE,
        VALIDATION_FAILED,
        REGION_ALREADY_EXISTS,
        STORAGE_ERROR
    }

    public static class CreationResult {
        private final Result result;
        private final Region region;
        private final RegionValidationService.Result validationResult;

        private CreationResult(
                Result result,
                Region region,
                RegionValidationService.Result validationResult
        ) {
            this.result = result;
            this.region = region;
            this.validationResult = validationResult;
        }

        public Result getResult() {
            return result;
        }

        public Region getRegion() {
            return region;
        }

        public RegionValidationService.Result getValidationResult() {
            return validationResult;
        }

        public boolean isSuccess() {
            return result == Result.SUCCESS;
        }
    }

    private final RegionManager regions;
    private final RegionValidationService validation;

    public RegionCreationService(
            RegionManager regions,
            RegionValidationService validation
    ) {
        if (regions == null || validation == null) {
            throw new IllegalArgumentException(
                    "RegionManager и RegionValidationService обязательны"
            );
        }

        this.regions = regions;
        this.validation = validation;
    }

    public CreationResult createMainRegion(
            UUID ownerId,
            String name,
            RegionBounds bounds,
            String group
    ) {
        if (ownerId == null) {
            return failure(Result.INVALID_OWNER, null);
        }

        RegionValidationService.Result check =
                validation.validateMainRegion(
                        ownerId,
                        name,
                        bounds,
                        group
                );

        if (check != RegionValidationService.Result.SUCCESS) {
            return failure(Result.VALIDATION_FAILED, check);
        }

        Region region = new Region(
                UUID.randomUUID(),
                name.trim(),
                ownerId,
                RegionType.MAIN,
                bounds
        );

        if (!regions.addRegion(region)) {
            return failure(Result.REGION_ALREADY_EXISTS, null);
        }

        return success(region);
    }

    public CreationResult createSubregion(
            UUID ownerId,
            String name,
            RegionBounds bounds,
            UUID parentId,
            String group
    ) {
        if (ownerId == null) {
            return failure(Result.INVALID_OWNER, null);
        }

        RegionValidationService.Result check =
                validation.validateSubregion(
                        ownerId,
                        name,
                        bounds,
                        parentId,
                        group
                );

        if (check != RegionValidationService.Result.SUCCESS) {
            return failure(Result.VALIDATION_FAILED, check);
        }

        Region parent = regions.getRegion(parentId);

        if (parent == null) {
            return failure(Result.VALIDATION_FAILED,
                    RegionValidationService.Result.PARENT_NOT_FOUND);
        }

        Region region = new Region(
                UUID.randomUUID(),
                name.trim(),
                ownerId,
                RegionType.SUBREGION,
                bounds
        );

        region.setParentId(parent.getId());

        if (!regions.addRegion(region)) {
            return failure(Result.REGION_ALREADY_EXISTS, null);
        }

        return success(region);
    }

    private CreationResult success(Region region) {
        return new CreationResult(
                Result.SUCCESS,
                region,
                RegionValidationService.Result.SUCCESS
        );
    }

    private CreationResult failure(
            Result result,
            RegionValidationService.Result validationResult
    ) {
        return new CreationResult(
                result,
                null,
                validationResult
        );
    }
}
