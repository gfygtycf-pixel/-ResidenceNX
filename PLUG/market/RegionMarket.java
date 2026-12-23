package me.eldoria.regions.market;

import me.eldoria.regions.integration.EconomyProvider;
import me.eldoria.regions.manager.RegionManager;
import me.eldoria.regions.model.Region;

import java.util.*;

public final class RegionMarket {

    private final Map<UUID, RegionListing> listings = new LinkedHashMap<>();

    private final RegionManager regions;
    private final EconomyProvider economy;

    public RegionMarket(RegionManager regions, EconomyProvider economy) {
        this.regions = regions;
        this.economy = economy;
    }

    public void createListing(RegionListing listing) {
        if (regions.getRegion(listing.getRegionId()) == null) {
            throw new IllegalArgumentException("Region not found");
        }

        for (RegionListing existing : listings.values()) {
            if (existing.getRegionId().equals(listing.getRegionId())) {
                throw new IllegalStateException("Already listed");
            }
        }

        listings.put(listing.getId(), listing);
    }

    public void cancelListing(UUID listingId, UUID seller) {
        RegionListing listing = listings.get(listingId);

        if (listing == null) return;

        if (!listing.getSellerId().equals(seller)) {
            throw new SecurityException("Not the seller");
        }

        listings.remove(listingId);
    }

    public Collection<RegionListing> getListings() {
        return Collections.unmodifiableCollection(listings.values());
    }

    public RegionListing getListing(UUID id) {
        return listings.get(id);
    }

    public boolean isEconomyConnected() {
        return economy != null;
    }
}