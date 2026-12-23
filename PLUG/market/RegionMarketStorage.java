package me.eldoria.regions.market;

import java.util.Collection;
import java.util.UUID;

public interface RegionMarketStorage {

    Collection<RegionListing> load();

    void save(Collection<RegionListing> listings);
}