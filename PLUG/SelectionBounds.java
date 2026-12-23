package me.eldoria.regions.selection;

public final class SelectionBounds {

    private final String world;

    private final int minX;
    private final int minY;
    private final int minZ;

    private final int maxX;
    private final int maxY;
    private final int maxZ;

    public SelectionBounds(SelectionPoint first, SelectionPoint second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Both points are required");
        }

        if (!first.getWorld().equals(second.getWorld())) {
            throw new IllegalArgumentException("Points must be in the same world");
        }

        this.world = first.getWorld();

        this.minX = Math.min(first.getX(), second.getX());
        this.minY = Math.min(first.getY(), second.getY());
        this.minZ = Math.min(first.getZ(), second.getZ());

        this.maxX = Math.max(first.getX(), second.getX());
        this.maxY = Math.max(first.getY(), second.getY());
        this.maxZ = Math.max(first.getZ(), second.getZ());
    }

    public String getWorld() {
        return world;
    }

    public int getMinX() {
        return minX;
    }

    public int getMinY() {
        return minY;
    }

    public int getMinZ() {
        return minZ;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getMaxZ() {
        return maxZ;
    }

    public long getWidth() {
        return (long) maxX - minX + 1;
    }

    public long getHeight() {
        return (long) maxY - minY + 1;
    }

    public long getLength() {
        return (long) maxZ - minZ + 1;
    }

    public long getVolume() {
        return Math.multiplyExact(
                Math.multiplyExact(getWidth(), getHeight()),
                getLength()
        );
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }
}