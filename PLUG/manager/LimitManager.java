package me.eldoria.regions.manager;

import me.eldoria.regions.model.GroupLimits;
import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionType;
import me.eldoria.regions.storage.GroupLimitsStorage;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class LimitManager {

    private final Map<String, GroupLimits> limits = new LinkedHashMap<>();

    private final GroupLimitsStorage storage;

    public LimitManager() {
        this(null);
    }

    public LimitManager(GroupLimitsStorage storage) {
        this.storage = storage;
    }

    public void load() throws IOException {
        if (storage == null) {
            return;
        }

        limits.clear();
        limits.putAll(storage.load());
    }

    public void save() throws IOException {
        if (storage == null) {
            return;
        }

        storage.save(limits);
    }

    public void setLimits(String group, GroupLimits groupLimits) {
        if (group == null || groupLimits == null) {
            throw new IllegalArgumentException("Группа и лимиты не могут быть null");
        }

        String key = normalize(group);

        if (key.isEmpty()) {
            throw new IllegalArgumentException("Название группы пустое");
        }

        limits.put(key, groupLimits);
    }

    public GroupLimits getLimits(String group) {
        if (group == null) {
            return null;
        }

        return limits.get(normalize(group));
    }

    public Map<String, GroupLimits> getAllLimits() {
        return Collections.unmodifiableMap(limits);
    }

    public boolean hasLimits(String group) {
        return getLimits(group) != null;
    }

    public boolean canCreateMainRegion(
            String group,
            UUID owner,
            RegionManager regionManager
    ) {
        GroupLimits groupLimits = getLimits(group);

        if (groupLimits == null || owner == null || regionManager == null) {
            return false;
        }

        long count = regionManager.getPlayerRegions(owner)
                .stream()
                .filter(region -> region.getType() == RegionType.MAIN)
                .count();

        return count < groupLimits.getMaxMainRegions();
    }

    public boolean canCreateSubregion(String group, long volume) {
        GroupLimits groupLimits = getLimits(group);

        if (groupLimits == null || !groupLimits.canCreateSubregions()) {
            return false;
        }

        return volume > 0 && volume <= groupLimits.getMaxSubregionVolume();
    }

    public boolean canCreateMainVolume(String group, long volume) {
        GroupLimits groupLimits = getLimits(group);

        if (groupLimits == null) {
            return false;
        }

        return volume > 0 && volume <= groupLimits.getMaxMainVolume();
    }

    public boolean canCreateMarketListing(String group, int currentListings) {
        GroupLimits groupLimits = getLimits(group);

        if (groupLimits == null || currentListings < 0) {
            return false;
        }

        return currentListings < groupLimits.getMaxMarketListings();
    }

    public boolean canTradeRegions(String group) {
        GroupLimits groupLimits = getLimits(group);

        return groupLimits != null && groupLimits.canTradeRegions();
    }

    public void removeLimits(String group) {
        if (group == null) {
            return;
        }

        limits.remove(normalize(group));
    }

    private String normalize(String group) {
        return group.trim().toLowerCase(Locale.ROOT);
    }
}