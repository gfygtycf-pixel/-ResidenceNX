package me.eldoria.regions.manager;

import me.eldoria.regions.model.GroupLimits;
import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class LimitManager {

    private final Map<String, GroupLimits> limits = new HashMap<>();

    public void setLimits(String group, GroupLimits value) {
        limits.put(normalize(group), value);
    }

    public GroupLimits getLimits(String group) {
        return limits.get(normalize(group));
    }

    public Map<String, GroupLimits> getAllLimits() {
        return Map.copyOf(limits);
    }

    public boolean canCreateMainRegion(
            String group, UUID owner, RegionManager regions) {

        GroupLimits value = getLimits(group);
        if (value == null) return false;

        long count = regions.getPlayerRegions(owner).stream()
                .filter(r -> r.getType() == RegionType.MAIN)
                .count();

        return count < value.getMaxMainRegions();
    }

    public boolean canCreateSubregion(String group, long volume) {
        GroupLimits value = getLimits(group);

        return value != null
                && value.canCreateSubregions()
                && volume <= value.getMaxSubregionVolume();
    }

    public boolean canCreateMainVolume(String group, long volume) {
        GroupLimits value = getLimits(group);

        return value != null && volume <= value.getMaxMainVolume();
    }

    private String normalize(String group) {
        return group.toLowerCase().trim();
    }
}