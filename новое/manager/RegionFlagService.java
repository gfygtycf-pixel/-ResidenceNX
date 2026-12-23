package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class RegionFlagService {

    public enum Result {
        SUCCESS,
        REGION_NOT_FOUND,
        NO_PERMISSION,
        INVALID_FLAG
    }

    public static class FlagEntry {
        private final RegionFlag flag;
        private final boolean enabled;
        private final String displayName;
        private final String description;

        public FlagEntry(
                RegionFlag flag,
                boolean enabled,
                String displayName,
                String description
        ) {
            this.flag = flag;
            this.enabled = enabled;
            this.displayName = displayName;
            this.description = description;
        }

        public RegionFlag getFlag() {
            return flag;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }
    }

    public Result setFlag(
            Region region,
            UUID actorId,
            RegionFlag flag,
            boolean enabled
    ) {
        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (actorId == null || !actorId.equals(region.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (flag == null) {
            return Result.INVALID_FLAG;
        }

        region.setFlag(flag, enabled);
        return Result.SUCCESS;
    }

    public Result resetFlag(
            Region region,
            UUID actorId,
            RegionFlag flag
    ) {
        if (region == null) {
            return Result.REGION_NOT_FOUND;
        }

        if (actorId == null || !actorId.equals(region.getOwner())) {
            return Result.NO_PERMISSION;
        }

        if (flag == null) {
            return Result.INVALID_FLAG;
        }

        region.setFlag(flag, null);
        return Result.SUCCESS;
    }

    public boolean isEnabled(Region region, RegionFlag flag) {
        if (region == null || flag == null) {
            return false;
        }

        Boolean value = region.getFlag(flag);
        return value != null && value;
    }

    public List<FlagEntry> getFlags(Region region) {
        if (region == null) {
            return Collections.emptyList();
        }

        List<FlagEntry> result = new ArrayList<>();

        for (RegionFlag flag : RegionFlag.values()) {
            Boolean value = region.getFlag(flag);

            result.add(new FlagEntry(
                    flag,
                    Boolean.TRUE.equals(value),
                    getDisplayName(flag),
                    getDescription(flag)
            ));
        }

        return Collections.unmodifiableList(result);
    }

    public boolean canManageFlags(Region region, UUID actorId) {
        return region != null
                && actorId != null
                && actorId.equals(region.getOwner());
    }

    private String getDisplayName(RegionFlag flag) {
        switch (flag) {
            case BUILD:
                return "Строительство";

            case BREAK:
                return "Ломание блоков";

            case CONTAINER:
                return "Доступ к сундукам";

            case INTERACT:
                return "Взаимодействие";

            case PVP:
                return "PvP";

            case EXPLOSION:
                return "Взрывы";

            case FIRE:
                return "Распространение огня";

            case MOB_SPAWN:
                return "Появление мобов";

            case MOB_DAMAGE:
                return "Урон от мобов";

            case ITEM_DROP:
                return "Выбрасывание предметов";

            case LIQUID_FLOW:
                return "Потоки жидкостей";

            case REDSTONE:
                return "Редстоун";

            default:
                return flag.name();
        }
    }

    private String getDescription(RegionFlag flag) {
        switch (flag) {
            case BUILD:
                return "Разрешить игрокам ставить блоки.";

            case BREAK:
                return "Разрешить игрокам ломать блоки.";

            case CONTAINER:
                return "Разрешить открывать сундуки и хранилища.";

            case INTERACT:
                return "Разрешить взаимодействовать с дверями, кнопками и механизмами.";

            case PVP:
                return "Разрешить урон между игроками.";

            case EXPLOSION:
                return "Разрешить разрушение блоков взрывами.";

            case FIRE:
                return "Разрешить распространение огня.";

            case MOB_SPAWN:
                return "Разрешить появление существ.";

            case MOB_DAMAGE:
                return "Разрешить мобам наносить урон.";

            case ITEM_DROP:
                return "Разрешить выбрасывать предметы.";

            case LIQUID_FLOW:
                return "Разрешить распространение воды и лавы.";

            case REDSTONE:
                return "Разрешить работу редстоун-механизмов.";

            default:
                return "Настройка защиты региона.";
        }
    }
}