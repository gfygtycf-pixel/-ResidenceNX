package me.eldoria.regions.manager;

import me.eldoria.regions.selection.RegionSelection;
import me.eldoria.regions.selection.SelectionMode;
import me.eldoria.regions.selection.SelectionPoint;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SelectionManager {

    private final Map<UUID, RegionSelection> selections =
            new ConcurrentHashMap<>();

    private SelectionMode mode = SelectionMode.HAND;

    public RegionSelection getSelection(UUID playerId) {
        if (playerId == null) {
            return null;
        }

        return selections.computeIfAbsent(
                playerId,
                id -> new RegionSelection()
        );
    }

    public void setPos1(UUID playerId, SelectionPoint point) {
        if (playerId == null || point == null) {
            return;
        }

        getSelection(playerId).setPos1(point);
    }

    public void setPos2(UUID playerId, SelectionPoint point) {
        if (playerId == null || point == null) {
            return;
        }

        getSelection(playerId).setPos2(point);
    }

    public void clearSelection(UUID playerId) {
        if (playerId == null) {
            return;
        }

        RegionSelection selection = selections.get(playerId);

        if (selection != null) {
            selection.clear();
        }
    }

    public void removeSelection(UUID playerId) {
        if (playerId != null) {
            selections.remove(playerId);
        }
    }

    public SelectionMode getMode() {
        return mode;
    }

    public void setMode(SelectionMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException(
                    "Режим выделения не может быть null"
            );
        }

        this.mode = mode;
    }

    public boolean hasSelection(UUID playerId) {
        RegionSelection selection = selections.get(playerId);

        return selection != null && selection.isComplete();
    }

    public int getActiveSelectionsCount() {
        return selections.size();
    }
}