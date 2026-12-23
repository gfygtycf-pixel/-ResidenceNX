package me.eldoria.regions.manager;

import me.eldoria.regions.model.*;

import java.util.*;

public final class RegionManager {

    private final Map<UUID, Region> regions = new LinkedHashMap<>();

    public void addRegion(Region region) {
        Objects.requireNonNull(region);

        if (regions.containsKey(region.getId())) {
            throw new IllegalArgumentException("Region already exists");
        }

        validateRegion(region);
        regions.put(region.getId(), region);
    }

    public void removeRegion(UUID id) {
        Region region = regions.get(id);
        if (region == null) return;

        for (Region child : getChildren(id)) {
            removeRegion(child.getId());
        }

        regions.remove(id);
    }

    public Region getRegion(UUID id) {
        return regions.get(id);
    }

    public Collection<Region> getAllRegions() {
        return Collections.unmodifiableCollection(regions.values());
    }

    public List<Region> getPlayerRegions(UUID owner) {
        List<Region> result = new ArrayList<>();

        for (Region region : regions.values()) {
            if (region.getOwnerId().equals(owner)) {
                result.add(region);
            }
        }

        return result;
    }

    public List<Region> getChildren(UUID parentId) {
        List<Region> result = new ArrayList<>();

        for (Region region : regions.values()) {
            if (parentId.equals(region.getParentId())) {
                result.add(region);
            }
        }

        return result;
    }

    public List<Region> getAt(String world, int x, int y, int z) {
        List<Region> result = new ArrayList<>();

        for (Region region : regions.values()) {
            RegionBounds bounds = region.getBounds();

            if (bounds.getWorld().equals(world)
                    && bounds.contains(x, y, z)) {
                result.add(region);
            }
        }

        result.sort(
                Comparator.comparingInt(Region::getPriority).reversed()
        );

        return result;
    }

    public Region getHighestPriorityAt(
            String world, int x, int y, int z) {

        List<Region> found = getAt(world, x, y, z);

        return found.isEmpty() ? null : found.get(0);
    }

    private void validateRegion(Region region) {
        if (region.getType() == RegionType.SUBREGION) {
            Region parent = regions.get(region.getParentId());

            if (parent == null) {
                throw new IllegalArgumentException("Parent region not found");
            }

            if (!parent.getBounds().contains(region.getBounds())) {
                throw new IllegalArgumentException(
                        "Subregion must be inside parent"
                );
            }
        } else if (region.getParentId() != null) {
            throw new IllegalArgumentException(
                    "Only subregions can have a parent"
            );
        }

        for (Region existing : regions.values()) {
            if (!existing.getBounds().intersects(region.getBounds())) {
                continue;
            }

            if (existing.getId().equals(region.getId())) continue;

            if (region.getType() == RegionType.SUBREGION
                    && region.getParentId().equals(existing.getId())) {
                continue;
            }

            if (existing.getType() == RegionType.SUBREGION
                    && region.getId().equals(existing.getParentId())) {
                continue;
            }

            if (region.getType() == RegionType.SUBREGION
                    && existing.getType() == RegionType.SUBREGION
                    && Objects.equals(
                            region.getParentId(), existing.getParentId())) {
                continue;
            }

            throw new IllegalArgumentException(
                    "Region overlaps another region"
            );
        }
    }
}