package me.eldoria.regions.manager;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionFlag;

import java.util.UUID;

public class FlagManager {

    public boolean setFlag(
            Region region,
            UUID actorId,
            RegionFlag flag,
            boolean value
    ) {
        if (region == null || actorId == null || flag == null) {
            return false;
        }

        if (!actorId.equals(region.getOwner())) {
            return false;
        }

        region.setFlag(flag, value);
        return true;
    }

    public boolean resetFlag(
            Region region,
            UUID actorId,
            RegionFlag flag
    ) {
        if (region == null || actorId == null || flag == null) {
            return false;
        }

        if (!actorId.equals(region.getOwner())) {
            return false;
        }

        region.setFlag(flag, null);
        return true;
    }

    public Boolean getFlag(Region region, RegionFlag flag) {
        if (region == null || flag == null) {
            return null;
        }

        return region.getFlag(flag);
    }

    public boolean isEnabled(Region region, RegionFlag flag) {
        return Boolean.TRUE.equals(getFlag(region, flag));
    }
}