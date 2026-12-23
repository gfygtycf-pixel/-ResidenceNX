package me.eldoria.regions.market;

import me.eldoria.regions.integration.EconomyProvider;
import me.eldoria.regions.manager.RegionManager;
import me.eldoria.regions.model.Region;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class RegionMarket {

    private final Map<UUID, RegionListing> listings =
            new LinkedHashMap<>();

    private final RegionManager regions;
    private final EconomyProvider economy;
    private final RegionMarketStorage storage;

    public RegionMarket(
            RegionManager regions,
            EconomyProvider economy,
            RegionMarketStorage storage
    ) {
        if (regions == null || storage == null) {
            throw new IllegalArgumentException(
                    "RegionManager and storage are required"
            );
        }

        this.regions = regions;
        this.economy = economy;
        this.storage = storage;
    }

    public synchronized void load() {
        listings.clear();

        for (RegionListing listing : storage.load()) {
            Region region = regions.getRegion(listing.getRegionId());

            if (region == null) {
                continue;
            }

            if (!region.getOwnerId().equals(listing.getSellerId())) {
                continue;
            }

            if (isRegionAlreadyListed(listing.getRegionId())) {
                continue;
            }

            listings.put(listing.getId(), listing);
        }

        save();
    }

    public synchronized void save() {
        storage.save(new ArrayList<>(listings.values()));
    }

    public synchronized RegionListing createListing(
            UUID seller,
            UUID regionId,
            long price
    ) {
        if (seller == null || regionId == null) {
            throw new IllegalArgumentException(
                    "Seller and region are required"
            );
        }

        if (price <= 0) {
            throw new IllegalArgumentException(
                    "Price must be positive"
            );
        }

        Region region = regions.getRegion(regionId);

        if (region == null) {
            throw new IllegalArgumentException("Region not found");
        }

        if (!region.getOwnerId().equals(seller)) {
            throw new SecurityException(
                    "Only the region owner can list it"
            );
        }

        if (isRegionAlreadyListed(regionId)) {
            throw new IllegalStateException(
                    "Region is already listed"
            );
        }

        RegionListing listing = new RegionListing(
                UUID.randomUUID(),
                regionId,
                seller,
                price
        );

        listings.put(listing.getId(), listing);

        try {
            save();
        } catch (RuntimeException exception) {
            listings.remove(listing.getId());
            throw exception;
        }

        return listing;
    }

    public synchronized boolean cancelListing(
            UUID listingId,
            UUID seller
    ) {
        RegionListing listing = listings.get(listingId);

        if (listing == null) {
            return false;
        }

        if (!listing.getSellerId().equals(seller)) {
            throw new SecurityException("Not the seller");
        }

        listings.remove(listingId);

        try {
            save();
        } catch (RuntimeException exception) {
            listings.put(listingId, listing);
            throw exception;
        }

        return true;
    }

    public synchronized boolean buy(
            UUID listingId,
            UUID buyer
    ) {
        if (buyer == null) {
            throw new IllegalArgumentException("Buyer is required");
        }

        if (economy == null || !economy.isAvailable()) {
            throw new IllegalStateException(
                    "Economy provider is unavailable"
            );
        }

        RegionListing listing = listings.get(listingId);

        if (listing == null) {
            return false;
        }

        if (buyer.equals(listing.getSellerId())) {
            throw new IllegalArgumentException(
                    "Cannot buy your own region"
            );
        }

        Region region = regions.getRegion(listing.getRegionId());

        if (region == null) {
            listings.remove(listingId);
            save();
            return false;
        }

        if (!region.getOwnerId().equals(listing.getSellerId())) {
            listings.remove(listingId);
            save();
            return false;
        }

        if (!economy.hasBalance(buyer, listing.getPrice())) {
            return false;
        }

        /*
         * Payment is transferred by the economy provider.
         * Ownership changes only after successful payment.
         */
        if (!economy.transfer(
                buyer,
                listing.getSellerId(),
                listing.getPrice()
        )) {
            return false;
        }

        region.transferOwnership(buyer);
        listings.remove(listingId);

        try {
            save();
        } catch (RuntimeException exception) {
            /*
             * The listing remains in memory only if save succeeds.
             * The caller must treat this as a failed persistence operation.
             * Cross-plugin rollback requires transaction support from
             * the actual economy implementation.
             */
            throw new IllegalStateException(
                    "Payment completed but market storage failed. "
                            + "Manual transaction reconciliation is required.",
                    exception
            );
        }

        return true;
    }

    public synchronized RegionListing getListing(UUID id) {
        return listings.get(id);
    }

    public synchronized Collection<RegionListing> getListings() {
        return new ArrayList<>(listings.values());
    }

    public synchronized int getListingsCount(UUID seller) {
        int count = 0;

        for (RegionListing listing : listings.values()) {
            if (listing.getSellerId().equals(seller)) {
                count++;
            }
        }

        return count;
    }

    public synchronized boolean isListed(UUID regionId) {
        return isRegionAlreadyListed(regionId);
    }

    private boolean isRegionAlreadyListed(UUID regionId) {
        for (RegionListing listing : listings.values()) {
            if (listing.getRegionId().equals(regionId)) {
                return true;
            }
        }

        return false;
    }

    public boolean isEconomyConnected() {
        return economy != null && economy.isAvailable();
    }
}