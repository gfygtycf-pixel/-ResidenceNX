
package me.eldoria.regions.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Region {

    private final UUID id;
    private final String name;
    private UUID owner;
    private final RegionType type;
    private final RegionBounds bounds;

    private UUID parentId;

    private final Map<UUID, RegionRole> members = new HashMap<>();
    private final Map<RegionFlag, Boolean> flags =
            new EnumMap<>(RegionFlag.class);

    private int priority;
    private final long createdAt;

    public Region(
            UUID id,
            String name,
            UUID owner,
            RegionType type,
            RegionBounds bounds
    ) {
        this(id, name, owner, type, bounds, System.currentTimeMillis());
    }

    public Region(
            UUID id,
            String name,
            UUID owner,
            RegionType type,
            RegionBounds bounds,
            long createdAt
    ) {
        if (id == null || name == null || owner == null
                || type == null || bounds == null) {
            throw new IllegalArgumentException(
                    "Данные региона не могут быть null"
            );
        }

        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Название региона не может быть пустым"
            );
        }

        this.id = id;
        this.name = name.trim();
        this.owner = owner;
        this.type = type;
        this.bounds = bounds;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        if (owner == null) {
            throw new IllegalArgumentException(
                    "Владелец не может быть null"
            );
        }

        this.owner = owner;
        members.remove(owner);
    }

    public RegionType getType() {
        return type;
    }

    public RegionBounds getBounds() {
        return bounds;
    }

    public UUID getParentId() {
        return parentId;
    }

    public void setParentId(UUID parentId) {
        this.parentId = parentId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public Map<UUID, RegionRole> getMembers() {
        return Collections.unmodifiableMap(members);
    }

    public boolean addMember(UUID playerId, RegionRole role) {
        if (playerId == null || role == null
                || playerId.equals(owner)
                || (role != RegionRole.MEMBER
                && role != RegionRole.MODERATOR)) {
            return false;
        }

        if (members.containsKey(playerId)) {
            return false;
        }

        members.put(playerId, role);
        return true;
    }

    public boolean setMemberRole(UUID playerId, RegionRole role) {
        if (playerId == null || role == null
                || playerId.equals(owner)
                || !members.containsKey(playerId)
                || (role != RegionRole.MEMBER
                && role != RegionRole.MODERATOR)) {
            return false;
        }

        members.put(playerId, role);
        return true;
    }

    public boolean removeMember(UUID playerId) {
        if (playerId == null || playerId.equals(owner)) {
            return false;
        }

        return members.remove(playerId) != null;
    }

    public RegionRole getRole(UUID playerId) {
        if (playerId == null) {
            return RegionRole.VISITOR;
        }

        if (owner.equals(playerId)) {
            return RegionRole.OWNER;
        }

        return members.getOrDefault(
                playerId,
                RegionRole.VISITOR
        );
    }

    public Map<RegionFlag, Boolean> getFlags() {
        return Collections.unmodifiableMap(flags);
    }

    public Boolean getFlag(RegionFlag flag) {
        return flags.get(flag);
    }

    public void setFlag(RegionFlag flag, Boolean value) {
        if (flag == null) {
            return;
        }

        if (value == null) {
            flags.remove(flag);
        } else {
            flags.put(flag, value);
        }
    }
}
