package me.eldoria.regions.storage;

import me.eldoria.regions.model.Region;

import java.util.Collection;
import java.util.UUID;

public interface RegionStorage {

    void load();

    void save();

    void saveRegion(Region region);

    void deleteRegion(UUID id);

    Collection<Region> getLoadedRegions();
}