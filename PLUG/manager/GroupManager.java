package me.eldoria.regions.manager;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

public final class GroupManager {

    private final Set<String> groups = new TreeSet<>(
            String.CASE_INSENSITIVE_ORDER
    );

    public void replaceGroups(Collection<String> newGroups) {
        groups.clear();

        for (String group : newGroups) {
            if (group != null && !group.isBlank()) {
                groups.add(group.trim());
            }
        }
    }

    public Set<String> getGroups() {
        return Set.copyOf(groups);
    }

    public boolean exists(String group) {
        return groups.contains(group);
    }
}