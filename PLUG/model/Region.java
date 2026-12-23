package me.eldoria.regions.model;

import java.util.*;

public final class Region {

    private final UUID id;
    private final String name;
    private final UUID ownerId;
    private final RegionType type;
    private final RegionBounds bounds;

    private UUID parentId;

    private final Map<UUID, RegionRole> members = new HashMap<>();
    private final Map<RegionFlag, Boolean> flags =
            new EnumMap<>(RegionFlag.class);

    private int priority;
    private long createdAt;

    public Region(UUID id, String name, UUID ownerId,
                  RegionType type, RegionBounds bounds,
                  UUID parentId) {

        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.type = Objects.requireNonNull(type);
        this.bounds = Objects.requireNonNull(bounds);
        this.parentId = parentId;
        this.createdAt = System.currentTimeMillis();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public UUID getOwnerId() { return ownerId; }
    public RegionType getType() { return type; }
    public RegionBounds getBounds() { return bounds; }
    public UUID getParentId() { return parentId; }
    public int getPriority() { return priority; }
    public long getCreatedAt() { return createdAt; }

    public void setParentId(UUID parentId) {
        this.parentId = parentId;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void addMember(UUID player, RegionRole role) {
        if (player.equals(ownerId)) return;
        members.put(player, role);
    }

    public void removeMember(UUID player) {
        members.remove(player);
    }

    public RegionRole getRole(UUID player) {
        if (ownerId.equals(player)) return RegionRole.OWNER;
        return members.getOrDefault(player, RegionRole.VISITOR);
    }

    public Map<UUID, RegionRole> getMembers() {
        return Collections.unmodifiableMap(members);
    }

    public void setFlag(RegionFlag flag, Boolean value) {
        if (value == null) {
            flags.remove(flag);
        } else {
            flags.put(flag, value);
        }
    }

    public Boolean getFlag(RegionFlag flag) {
        return flags.get(flag);
    }

    public Map<RegionFlag, Boolean> getFlags() {
        return Collections.unmodifiableMap(flags);
    }
}