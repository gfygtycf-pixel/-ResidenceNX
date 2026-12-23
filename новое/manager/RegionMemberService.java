package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionRole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RegionMemberService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        NO_PERMISSION,
        INVALID_PLAYER,
        INVALID_ROLE,
        ALREADY_MEMBER,
        NOT_MEMBER,
        CANNOT_EDIT_OWNER,
        CANNOT_EDIT_SELF
    }

    public static class MemberInfo {
        private final UUID playerId;
        private final RegionRole role;

        public MemberInfo(UUID playerId, RegionRole role) {
            this.playerId = playerId;
            this.role = role;
        }

        public UUID getPlayerId() {
            return playerId;
        }

        public RegionRole getRole() {
            return role;
        }
    }

    /**
     * Добавляет игрока в регион.
     * Управлять участниками пока может только владелец.
     */
    public Result addMember(
            Region region,
            UUID actorId,
            UUID targetId,
            RegionRole role
    ) {
        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (!isOwner(region, actorId)) {
            return Result.NO_PERMISSION;
        }

        if (targetId == null || targetId.equals(region.getOwner())) {
            return Result.INVALID_PLAYER;
        }

        if (targetId.equals(actorId)) {
            return Result.CANNOT_EDIT_SELF;
        }

        if (!isAllowedRole(role)) {
            return Result.INVALID_ROLE;
        }

        if (region.getMembers().containsKey(targetId)) {
            return Result.ALREADY_MEMBER;
        }

        region.addMember(targetId, role);
        return Result.SUCCESS;
    }

    /**
     * Изменяет роль участника.
     */
    public Result changeRole(
            Region region,
            UUID actorId,
            UUID targetId,
            RegionRole newRole
    ) {
        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (!isOwner(region, actorId)) {
            return Result.NO_PERMISSION;
        }

        if (targetId == null) {
            return Result.INVALID_PLAYER;
        }

        if (targetId.equals(region.getOwner())) {
            return Result.CANNOT_EDIT_OWNER;
        }

        if (targetId.equals(actorId)) {
            return Result.CANNOT_EDIT_SELF;
        }

        if (!isAllowedRole(newRole)) {
            return Result.INVALID_ROLE;
        }

        if (!region.getMembers().containsKey(targetId)) {
            return Result.NOT_MEMBER;
        }

        region.setMemberRole(targetId, newRole);
        return Result.SUCCESS;
    }

    /**
     * Удаляет участника из региона.
     */
    public Result removeMember(
            Region region,
            UUID actorId,
            UUID targetId
    ) {
        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (!isOwner(region, actorId)) {
            return Result.NO_PERMISSION;
        }

        if (targetId == null) {
            return Result.INVALID_PLAYER;
        }

        if (targetId.equals(region.getOwner())) {
            return Result.CANNOT_EDIT_OWNER;
        }

        if (targetId.equals(actorId)) {
            return Result.CANNOT_EDIT_SELF;
        }

        if (!region.getMembers().containsKey(targetId)) {
            return Result.NOT_MEMBER;
        }

        region.removeMember(targetId);
        return Result.SUCCESS;
    }

    /**
     * Возвращает список участников региона.
     */
    public List<MemberInfo> getMembers(Region region) {
        if (region == null) {
            return Collections.emptyList();
        }

        List<MemberInfo> result = new ArrayList<>();

        for (Map.Entry<UUID, RegionRole> entry
                : region.getMembers().entrySet()) {

            result.add(new MemberInfo(
                    entry.getKey(),
                    entry.getValue()
            ));
        }

        return Collections.unmodifiableList(result);
    }

    public boolean isOwner(Region region, UUID playerId) {
        return region != null
                && playerId != null
                && playerId.equals(region.getOwner());
    }

    private boolean isAllowedRole(RegionRole role) {
        return role == RegionRole.MEMBER
                || role == RegionRole.MODERATOR;
    }
}