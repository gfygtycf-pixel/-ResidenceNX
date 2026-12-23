package me.eldoria.regions.integration;

import me.eldoria.regions.manager.GroupManager;

import java.util.Collection;

public final class LuckPermsHook {

    private final GroupManager groupManager;
    private boolean connected;

    public LuckPermsHook(GroupManager groupManager) {
        this.groupManager = groupManager;
    }

    public void updateGroups(Collection<String> groups) {
        groupManager.replaceGroups(groups);
        connected = true;
    }

    public boolean isConnected() {
        return connected;
    }

    public void disconnect() {
        connected = false;
    }
}