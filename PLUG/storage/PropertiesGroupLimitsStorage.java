package me.eldoria.regions.storage;

import me.eldoria.regions.model.GroupLimits;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public class PropertiesGroupLimitsStorage implements GroupLimitsStorage {

    private final File file;

    public PropertiesGroupLimitsStorage(File file) {
        this.file = file;
    }

    @Override
    public Map<String, GroupLimits> load() throws IOException {
        Map<String, GroupLimits> result = new LinkedHashMap<>();

        if (!file.exists()) {
            return result;
        }

        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        }

        for (String propertyName : properties.stringPropertyNames()) {
            if (!propertyName.startsWith("group.")) {
                continue;
            }

            String[] parts = propertyName.split("\\.");

            if (parts.length != 3) {
                continue;
            }

            String encodedGroup = parts[1];
            String group;

            try {
                group = new String(
                        Base64.getUrlDecoder().decode(encodedGroup),
                        java.nio.charset.StandardCharsets.UTF_8
                );
            } catch (IllegalArgumentException exception) {
                continue;
            }

            String prefix = "group." + encodedGroup + ".";

            try {
                int maxMainRegions = Integer.parseInt(
                        properties.getProperty(prefix + "maxMainRegions", "3")
                );

                long maxMainVolume = Long.parseLong(
                        properties.getProperty(prefix + "maxMainVolume", "100000")
                );

                long maxSubregionVolume = Long.parseLong(
                        properties.getProperty(prefix + "maxSubregionVolume", "50000")
                );

                int maxMarketListings = Integer.parseInt(
                        properties.getProperty(prefix + "maxMarketListings", "1")
                );

                boolean canCreateSubregions = Boolean.parseBoolean(
                        properties.getProperty(prefix + "canCreateSubregions", "true")
                );

                boolean canTradeRegions = Boolean.parseBoolean(
                        properties.getProperty(prefix + "canTradeRegions", "false")
                );

                GroupLimits limits = new GroupLimits(
                        maxMainRegions,
                        maxMainVolume,
                        maxSubregionVolume,
                        maxMarketListings,
                        canCreateSubregions,
                        canTradeRegions
                );

                result.put(group, limits);

            } catch (NumberFormatException exception) {
                throw new IOException(
                        "Некорректные лимиты группы: " + group,
                        exception
                );
            }
        }

        return result;
    }

    @Override
    public void save(Map<String, GroupLimits> limits) throws IOException {
        File parent = file.getParentFile();

        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Не удалось создать папку: " + parent);
        }

        Properties properties = new Properties();

        for (Map.Entry<String, GroupLimits> entry : limits.entrySet()) {
            String group = entry.getKey();
            GroupLimits value = entry.getValue();

            String encodedGroup = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(
                            group.getBytes(java.nio.charset.StandardCharsets.UTF_8)
                    );

            String prefix = "group." + encodedGroup + ".";

            properties.setProperty(
                    prefix + "maxMainRegions",
                    String.valueOf(value.getMaxMainRegions())
            );

            properties.setProperty(
                    prefix + "maxMainVolume",
                    String.valueOf(value.getMaxMainVolume())
            );

            properties.setProperty(
                    prefix + "maxSubregionVolume",
                    String.valueOf(value.getMaxSubregionVolume())
            );

            properties.setProperty(
                    prefix + "maxMarketListings",
                    String.valueOf(value.getMaxMarketListings())
            );

            properties.setProperty(
                    prefix + "canCreateSubregions",
                    String.valueOf(value.canCreateSubregions())
            );

            properties.setProperty(
                    prefix + "canTradeRegions",
                    String.valueOf(value.canTradeRegions())
            );
        }

        try (FileOutputStream output = new FileOutputStream(file)) {
            properties.store(output, "EldoriaRegions group limits");
        }
    }
}