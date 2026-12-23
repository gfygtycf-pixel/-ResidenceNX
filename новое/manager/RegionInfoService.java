package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionRole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class RegionInfoService {

    private final RegionManager regions;
    private final RegionHierarchyService hierarchy;
    private final RegionMemberService members;

    public RegionInfoService(
            RegionManager regions,
            RegionHierarchyService hierarchy,
            RegionMemberService members
    ) {
        if (regions == null || hierarchy == null || members == null) {
            throw new IllegalArgumentException("Зависимости обязательны");
        }

        this.regions = regions;
        this.hierarchy = hierarchy;
        this.members = members;
    }

    public RegionInfo getInfo(UUID regionId) {
        Region region = regions.getRegion(regionId);

        if (region == null) {
            return null;
        }

        List<Region> children = hierarchy.getChildren(regionId);
        List<Region> ancestors = hierarchy.getAncestors(region);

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
                region.getPriority(),
                region.getCreatedAt(),
                region.getParentId(),
                children.size(),
                ancestors.size(),
                members.getMembers(region).size(),
                countEnabledFlags(region)
        );
    }

    private int countEnabledFlags(Region region) {
        int count = 0;

        for (RegionFlag flag : RegionFlag.values()) {
            if (Boolean.TRUE.equals(region.getFlag(flag))) {
                count++;
            }
        }

        return count;
    }

    public static class RegionInfo {
        private final UUID id;
        private final String name;
        private final UUID ownerId;
        private final String type;
        private final String world;
        private final int minX, minY, minZ;
        private final int maxX, maxY, maxZ;
        private final long volume;
        private final int priority;
        private final long createdAt;
        private final UUID parentId;
        private final int childrenCount;
        private final int ancestorsCount;
        private final int membersCount;
        private final int enabledFlagsCount;

        public RegionInfo(
                UUID id, String name, UUID ownerId, String type,
                String world,
                int minX, int minY, int minZ,
                int maxX, int maxY, int maxZ,
                long volume, int priority, long createdAt,
                UUID parentId, int childrenCount, int ancestorsCount,
                int membersCount, int enabledFlagsCount
        ) {
            this.id = id;
            this.name = name;
            this.ownerId = ownerId;
            this.type = type;
            this.world = world;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
            this.volume = volume;
            this.priority = priority;
            this.createdAt = createdAt;
            this.parentId = parentId;
            this.childrenCount = childrenCount;
            this.ancestorsCount = ancestorsCount;
            this.membersCount = membersCount;
            this.enabledFlagsCount = enabledFlagsCount;
        }

        public UUID getId() { return id; }
        public String getName() { return name; }
        public UUID getOwnerId() { return ownerId; }
        public String getType() { return type; }
        public String getWorld() { return world; }
        public int getMinX() { return minX; }
        public int getMinY() { return minY; }
        public int getMinZ() { return minZ; }
        public int getMaxX() { return maxX; }
        public int getMaxY() { return maxY; }
        public int getMaxZ() { return maxZ; }
        public long getVolume() { return volume; }
        public int getPriority() { return priority; }
        public long getCreatedAt() { return createdAt; }
        public UUID getParentId() { return parentId; }
        public int getChildrenCount() { return childrenCount; }
        public int getAncestorsCount() { return ancestorsCount; }
        public int getMembersCount() { return membersCount; }
        public int getEnabledFlagsCount() { return enabledFlagsCount; }
    }
}