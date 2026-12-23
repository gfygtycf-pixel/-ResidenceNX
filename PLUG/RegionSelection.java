package me.eldoria.regions.selection;

public final class RegionSelection {

    private SelectionPoint firstPoint;
    private SelectionPoint secondPoint;

    public void setFirstPoint(SelectionPoint point) {
        this.firstPoint = point;
    }

    public void setSecondPoint(SelectionPoint point) {
        this.secondPoint = point;
    }

    public SelectionPoint getFirstPoint() {
        return firstPoint;
    }

    public SelectionPoint getSecondPoint() {
        return secondPoint;
    }

    public boolean isComplete() {
        return firstPoint != null && secondPoint != null;
    }

    public boolean isSameWorld() {
        return isComplete()
                && firstPoint.getWorld().equals(secondPoint.getWorld());
    }

    public boolean isValid() {
        return isComplete() && isSameWorld();
    }

    public SelectionBounds getBounds() {
        if (!isValid()) {
            throw new IllegalStateException(
                    "Selection is incomplete or points are in different worlds"
            );
        }

        return new SelectionBounds(firstPoint, secondPoint);
    }

    public void clear() {
        firstPoint = null;
        secondPoint = null;
    }
}