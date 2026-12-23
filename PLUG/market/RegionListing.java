package me.eldoria.regions.market;

import java.util.UUID;

public final class RegionListing {

    private final UUID id;
    private final UUID regionId;
    private final UUID sellerId;
    private final long price;
    private final long createdAt;

    public RegionListing(
            UUID id,
            UUID regionId,
            UUID sellerId,
            long price
    ) {
        this(id, regionId, sellerId, price, System.currentTimeMillis());
    }

    public RegionListing(
            UUID id,
            UUID regionId,
            UUID sellerId,
            long price,
            long createdAt
    ) {
        if (id == null || regionId == null || sellerId == null) {
            throw new IllegalArgumentException("Listing fields cannot be null");
        }

        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }

        if (createdAt <= 0) {
            throw new IllegalArgumentException("Invalid creation date");
        }

        this.id = id;
        this.regionId = regionId;
        this.sellerId = sellerId;
        this.price = price;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRegionId() {
        return regionId;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public long getPrice() {
        return price;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}