package me.eldoria.regions.selection;

import java.util.Objects;

public final class SelectionPoint {

    private final String world;
    private final int x;
    private final int y;
    private final int z;

    public SelectionPoint(String world, int x, int y, int z) {
        this.world = Objects.requireNonNull(world, "World cannot be null");
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public String getWorld() {
        return world;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }
}