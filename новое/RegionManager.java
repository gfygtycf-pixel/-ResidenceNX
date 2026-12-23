package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionType;
import me.eldoria.regions.storage.RegionStorage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RegionManager {

    private final Map<UUID, Region> regions = new LinkedHashMap<>();
    private final RegionStorage storage;

    public RegionManager() {
        this(null);
    }

    public RegionManager(RegionStorage storage) {
        this.storage = storage;
    }

    // Загрузка регионов из хранилища без повторной записи.
    public synchronized void loadFromStorage() {
        if (storage == null) {
            return;
        }

        regions.clear();

        Collection<Region> loaded = storage.getLoadedRegions();

        if (loaded == null) {
            return;
        }

        for (Region region : new ArrayList<>(loaded)) {
            if (region != null) {
                regions.put(region.getId(), region);
            }
        }
    }

    public synchronized void addRegion(Region region) {
        if (region == null) {
            throw new IllegalArgumentException("Регион не может быть null");
        }

        if (regions.containsKey(region.getId())) {
            throw new IllegalArgumentException(
                    "Регион с таким UUID уже существует"
            );
        }

        regions.put(region.getId(), region);

        if (storage != null) {
            storage.saveRegion(region);
        }
    }

    public synchronized boolean removeRegion(UUID regionId) {
        if (regionId == null || !regions.containsKey(regionId)) {
            return false;
        }

        List<UUID> children = getChildren(regionId)
                .stream()
                .map(Region::getId)
                .toList();

        for (UUID childId : children) {
            removeRegion(childId);
        }

        regions.remove(regionId);

        if (storage != null) {
            storage.deleteRegion(regionId);
        }

        return true;
    }

    public synchronized Region getRegion(UUID id) {
        return id == null ? null : regions.get(id);
    }

    public synchronized Region getRegionByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        for (Region region : regions.values()) {
            if (region.getName().equalsIgnoreCase(name)) {
                return region;
            }
        }

        return null;
    }

    public synchronized boolean isNameTaken(String name) {
        return getRegionByName(name) != null;
    }

    public synchronized Collection<Region> getAllRegions() {
        return List.copyOf(regions.values());
    }

    public synchronized List<Region> getPlayerRegions(UUID owner) {
        if (owner == null) {
            return List.of();
        }

        List<Region> result = new ArrayList<>();

        for (Region region : regions.values()) {
            if (owner.equals(region.getOwner())) {
                result.add(region);
            }
        }

        return result;
    }

    public synchronized List<Region> getChildren(UUID parentId) {
        if (parentId == null) {
            return List.of();
        }

        List<Region> result = new ArrayList<>();

        for (Region region : regions.values()) {
            if (parentId.equals(region.getParentId())) {
                result.add(region);
            }
        }

        return result;
    }

    public synchronized Region getAt(
            String world,
            int x,
            int y,
            int z
    ) {
        if (world == null) {
            return null;
        }

        return regions.values()
                .stream()
                .filter(region -> region.getBounds()
                        .getWorld().equalsIgnoreCase(world))
                .filter(region -> region.getBounds().contains(x, y, z))
                .max(Comparator.comparingInt(Region::getPriority))
                .orElse(null);
    }

    public synchronized String validateRegion(
            Region region,
            UUID ignoredRegionId
    ) {
        if (region == null) {
            return "Регион не задан.";
        }

        if (region.getName() == null || region.getName().isBlank()) {
            return "Название региона не может быть пустым.";
        }

        if (region.getBounds() == null) {
            return "Границы региона не заданы.";
        }

        if (region.getBounds().getVolume() <= 0) {
            return "Некорректный объём региона.";
        }

        Region sameName = getRegionByName(region.getName());

        if (sameName != null
                && !sameName.getId().equals(ignoredRegionId)) {
            return "Регион с таким названием уже существует.";
        }

        if (region.getType() == RegionType.SUBREGION) {
            return validateSubregion(region, ignoredRegionId);
        }

        if (region.getParentId() != null) {
            return "Основной регион не может иметь родительский регион.";
        }

        for (Region existing : regions.values()) {
            if (existing.getId().equals(ignoredRegionId)) {
                continue;
            }

            if (!sameWorld(region, existing)) {
                continue;
            }

            if (region.getBounds().intersects(existing.getBounds())) {
                return "Границы региона пересекаются с регионом "
                        + existing.getName() + ".";
            }
        }

        return null;
    }

    private String validateSubregion(
            Region region,
            UUID ignoredRegionId
    ) {
        if (region.getParentId() == null) {
            return "У подрегиона должен быть родительский регион.";
        }

        Region parent = regions.get(region.getParentId());

        if (parent == null) {
            return "Родительский регион не найден.";
        }

        if (parent.getType() != RegionType.MAIN) {
            return "Родителем подрегиона должен быть основной регион.";
        }

        if (!sameWorld(region, parent)) {
            return "Подрегион и родитель должны находиться в одном мире.";
        }

        if (!parent.getBounds().contains(region.getBounds())) {
            return "Подрегион должен полностью находиться внутри родителя.";
        }

        for (Region existing : regions.values()) {
            if (existing.getId().equals(ignoredRegionId)) {
                continue;
            }

            if (existing.getType() != RegionType.SUBREGION) {
                continue;
            }

            if (!region.getParentId().equals(existing.getParentId())) {
                continue;
            }

            if (region.getBounds().intersects(existing.getBounds())) {
                return "Подрегион пересекается с подрегионом "
                        + existing.getName() + ".";
            }
        }

        return null;
    }

    public synchronized Region getHighestPriorityAt(
            String world,
            int x,
            int y,
            int z
    ) {
        return getAt(world, x, y, z);
    }

    private boolean sameWorld(Region first, Region second) {
        return first.getBounds().getWorld()
                .equalsIgnoreCase(second.getBounds().getWorld());
    }

    public synchronized int getRegionCount() {
        return regions.size();
    }

    public synchronized int getPlayerRegionCount(UUID owner) {
        return getPlayerRegions(owner).size();
    }

    public synchronized void clear() {
        if (storage != null) {
            for (UUID id : new ArrayList<>(regions.keySet())) {
                storage.deleteRegion(id);
            }
        }

        regions.clear();
    }

    public synchronized void save() {
        if (storage != null) {
            storage.save();
        }
    }
}