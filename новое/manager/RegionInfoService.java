package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionRole;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RegionInfoService {

    private final RegionManager regions;
    private final RegionHierarchyService hierarchy;

    public RegionInfoService(
            RegionManager regions,
            RegionHierarchyService hierarchy
    ) {
        if (regions == null || hierarchy == null) {
            throw new IllegalArgumentException(
                    "RegionManager и RegionHierarchyService не могут быть null"
            );
        }

        this.regions = regions;
        this.hierarchy = hierarchy;
    }

    public RegionInfo getInfo(UUID regionId) {
        if (regionId == null) {
            return null;
        }

        Region region = regions.getRegion(regionId);

        if (region == null) {
            return null;
        }

        List<UUID> children = new ArrayList<>();

        for (Region child : hierarchy.getChildren(regionId)) {
            children.add(child.getId());
        }

        List<UUID> ancestors = hierarchy.getAncestors(regionId);

        List<RegionFlag> enabledFlags = new ArrayList<>();

        for (RegionFlag flag : RegionFlag.values()) {
            if (region.getFlag(flag)) {
                enabledFlags.add(flag);
            }
        }

        return new RegionInfo(
                region.getId(),
                region.getName(),
                region.getOwner(),
                region.getType().name(),
                region.getBounds().getWorld(),
                region.getBounds().getMinX(),
                region.getBounds().getMinY(),
                region.getBounds().getMinZ(),
                region.getBounds().getMaxX(),
                region.getBounds().getMaxY(),
                region.getBounds().getMaxZ(),
                region.getBounds().getVolume(),
                region.getMembers().size(),
                children,
                ancestors,
                enabledFlags,
                region.getPriority()
        );
    }

    public static class RegionInfo {

        private final UUID id;
        private final String name;
        private final UUID owner;
        private final String type;
        private final String world;

        private final int minX;
        private final int minY;
        private final int minZ;

        private final int maxX;
        private final int maxY;
        private final int maxZ;

        private final long volume;
        private final int memberCount;

        private final List<UUID> children;
        private final List<UUID> ancestors;
        private final List<RegionFlag> enabledFlags;

        private final int priority;

        public RegionInfo(
                UUID id,
                String name,
                UUID owner,
                String type,
                String world,
                int minX,
                int minY,
                int minZ,
                int maxX,
                int maxY,
                int maxZ,
                long volume,
                int memberCount,
                List<UUID> children,
                List<UUID> ancestors,
                List<RegionFlag> enabledFlags,
                int priority
        ) {
            this.id = id;
            this.name = name;
            this.owner = owner;
            this.type = type;
            this.world = world;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
            this.volume = volume;
            this.memberCount = memberCount;
            this.children = new ArrayList<>(children);
            this.ancestors = new ArrayList<>(ancestors);
            this.enabledFlags = new ArrayList<>(enabledFlags);
            this.priority = priority;
        }

        public UUID getId() { return id; }
        public String getName() { return name; }
        public UUID getOwner() { return owner; }
        public String getType() { return type; }
        public String getWorld() { return world; }

        public int getMinX() { return minX; }
        public int getMinY() { return minY; }
        public int getMinZ() { return minZ; }

        public int getMaxX() { return maxX; }
        public int getMaxY() { return maxY; }
        public int getMaxZ() { return maxZ; }

        public long getVolume() { return volume; }
        public int getMemberCount() { return memberCount; }

        public List<UUID> getChildren() {
            return new ArrayList<>(children);
        }

        public List<UUID> getAncestors() {
            return new ArrayList<>(ancestors);
        }

        public List<RegionFlag> getEnabledFlags() {
            return new ArrayList<>(enabledFlags);
        }

        public int getPriority() { return priority; }
    }
}