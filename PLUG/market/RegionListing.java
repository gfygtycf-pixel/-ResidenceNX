package me.eldoria.regions.market;

import java.util.UUID;

public final class RegionListing {

    private final UUID id;
    private final UUID regionId;
    private final UUID sellerId;
    private final long price;
    private final long createdAt;

    public RegionListing(UUID id, UUID regionId,
                         UUID sellerId, long price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }

        this.id = id;
        this.regionId = regionId;
        this.sellerId = sellerId;
        this.price = price;
        this.createdAt = System.currentTimeMillis();
    }

    public UUID getId() { return id; }
    public UUID getRegionId() { return regionId; }
    public UUID getSellerId() { return sellerId; }
    public long getPrice() { return price; }
    public long getCreatedAt() { return createdAt; }
}