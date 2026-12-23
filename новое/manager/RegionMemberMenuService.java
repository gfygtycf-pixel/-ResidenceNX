package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionRole;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RegionMemberMenuService {

    public static class PlayerEntry {
        private final UUID playerId;
        private final String playerName;

        public PlayerEntry(UUID playerId, String playerName) {
            if (playerId == null || playerName == null
                    || playerName.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Некорректные данные игрока"
                );
            }

            this.playerId = playerId;
            this.playerName = playerName;
        }

        public UUID getPlayerId() {
            return playerId;
        }

        public String getPlayerName() {
            return playerName;
        }
    }

    public static class MemberEntry {
        private final UUID playerId;
        private final String playerName;
        private final RegionRole role;

        public MemberEntry(
                UUID playerId,
                String playerName,
                RegionRole role
        ) {
            this.playerId = playerId;
            this.playerName = playerName;
            this.role = role;
        }

        public UUID getPlayerId() {
            return playerId;
        }

        public String getPlayerName() {
            return playerName;
        }

        public RegionRole getRole() {
            return role;
        }

        public String getRoleDisplayName() {
            if (role == RegionRole.MODERATOR) {
                return "Модератор";
            }

            if (role == RegionRole.MEMBER) {
                return "Участник";
            }

            return "Неизвестно";
        }
    }

    /**
     * Игроки, которых можно добавить в регион.
     * Исключает владельца и тех, кто уже состоит в регионе.
     */
    public List<PlayerEntry> getAvailablePlayers(
            Region region,
            UUID actorId,
            Collection<PlayerEntry> onlinePlayers
    ) {
        if (region == null || actorId == null
                || onlinePlayers == null) {
            return Collections.emptyList();
        }

        if (!actorId.equals(region.getOwner())) {
            return Collections.emptyList();
        }

        List<PlayerEntry> result = new ArrayList<>();

        for (PlayerEntry player : onlinePlayers) {
            if (player == null) {
                continue;
            }

            UUID playerId = player.getPlayerId();

            if (playerId.equals(region.getOwner())) {
                continue;
            }

            if (region.getMembers().containsKey(playerId)) {
                continue;
            }

            result.add(player);
        }

        return Collections.unmodifiableList(result);
    }

    /**
     * Список участников с отображаемыми никами.
     */
    public List<MemberEntry> getMemberEntries(
            Region region,
            Collection<PlayerEntry> knownPlayers
    ) {
        if (region == null) {
            return Collections.emptyList();
        }

        List<MemberEntry> result = new ArrayList<>();

        for (Map.Entry<UUID, RegionRole> member
                : region.getMembers().entrySet()) {

            UUID playerId = member.getKey();

            String playerName = findPlayerName(
                    playerId,
                    knownPlayers
            );

            result.add(new MemberEntry(
                    playerId,
                    playerName,
                    member.getValue()
            ));
        }

        return Collections.unmodifiableList(result);
    }

    private String findPlayerName(
            UUID playerId,
            Collection<PlayerEntry> players
    ) {
        if (players != null) {
            for (PlayerEntry player : players) {
                if (player != null
                        && player.getPlayerId().equals(playerId)) {
                    return player.getPlayerName();
                }
            }
        }

        // Если игрок не в сети, пока показываем его UUID.
        return playerId.toString();
    }

    public boolean canManageMembers(
            Region region,
            UUID actorId
    ) {
        return region != null
                && actorId != null
                && actorId.equals(region.getOwner());
    }
}