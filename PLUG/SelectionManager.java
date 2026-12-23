package me.eldoria.regions.manager;

import me.eldoria.regions.selection.RegionSelection;
import me.eldoria.regions.selection.SelectionMode;
import me.eldoria.regions.selection.SelectionPoint;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SelectionManager {

    private final Map<UUID, RegionSelection> selections = new HashMap<>();

    private SelectionMode selectionMode = SelectionMode.HAND;

    public RegionSelection getOrCreate(UUID playerId) {
        return selections.computeIfAbsent(
                playerId,
                id -> new RegionSelection()
        );
    }

    public RegionSelection get(UUID playerId) {
        return selections.get(playerId);
    }

    public void setFirstPoint(UUID playerId, SelectionPoint point) {
        getOrCreate(playerId).setFirstPoint(point);
    }

    public void setSecondPoint(UUID playerId, SelectionPoint point) {
        getOrCreate(playerId).setSecondPoint(point);
    }

    public void remove(UUID playerId) {
        selections.remove(playerId);
    }

    public void clearSelection(UUID playerId) {
        RegionSelection selection = selections.get(playerId);

        if (selection != null) {
            selection.clear();
        }
    }

    public void clearAll() {
        selections.clear();
    }

    public SelectionMode getSelectionMode() {
        return selectionMode;
    }

    public void setSelectionMode(SelectionMode selectionMode) {
        if (selectionMode == null) {
            throw new IllegalArgumentException("Selection mode cannot be null");
        }

        this.selectionMode = selectionMode;
    }

    public int getActiveSelectionsCount() {
        return selections.size();
    }
}