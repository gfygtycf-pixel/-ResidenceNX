package me.eldoria.regions.storage;

import me.eldoria.regions.model.GroupLimits;

import java.io.IOException;
import java.util.Map;

public interface GroupLimitsStorage {

    Map<String, GroupLimits> load() throws IOException;

    void save(Map<String, GroupLimits> limits) throws IOException;
}