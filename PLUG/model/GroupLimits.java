package me.eldoria.regions.model;

public final class GroupLimits {

    private int maxMainRegions;
    private long maxMainVolume;
    private long maxSubregionVolume;
    private int maxMarketListings;
    private boolean canCreateSubregions;
    private boolean canTradeRegions;

    public GroupLimits(int maxMainRegions,
                       long maxMainVolume,
                       long maxSubregionVolume,
                       int maxMarketListings,
                       boolean canCreateSubregions,
                       boolean canTradeRegions) {
        this.maxMainRegions = maxMainRegions;
        this.maxMainVolume = maxMainVolume;
        this.maxSubregionVolume = maxSubregionVolume;
        this.maxMarketListings = maxMarketListings;
        this.canCreateSubregions = canCreateSubregions;
        this.canTradeRegions = canTradeRegions;
    }

    public int getMaxMainRegions() { return maxMainRegions; }
    public long getMaxMainVolume() { return maxMainVolume; }
    public long getMaxSubregionVolume() { return maxSubregionVolume; }
    public int getMaxMarketListings() { return maxMarketListings; }
    public boolean canCreateSubregions() { return canCreateSubregions; }
    public boolean canTradeRegions() { return canTradeRegions; }

    public void setMaxMainRegions(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative limit");
        maxMainRegions = value;
    }

    public void setMaxMainVolume(long value) {
        if (value < 0) throw new IllegalArgumentException("Negative limit");
        maxMainVolume = value;
    }

    public void setMaxSubregionVolume(long value) {
        if (value < 0) throw new IllegalArgumentException("Negative limit");
        maxSubregionVolume = value;
    }

    public void setMaxMarketListings(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative limit");
        maxMarketListings = value;
    }

    public void setCanCreateSubregions(boolean value) {
        canCreateSubregions = value;
    }

    public void setCanTradeRegions(boolean value) {
        canTradeRegions = value;
    }
}