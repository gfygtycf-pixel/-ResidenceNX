package me.eldoria.regions.storage;

import me.eldoria.regions.model.Region;
import me.eldoria.regions.model.RegionBounds;
import me.eldoria.regions.model.RegionFlag;
import me.eldoria.regions.model.RegionRole;
import me.eldoria.regions.model.RegionType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

public final class PropertiesRegionStorage implements RegionStorage {

    private final Path file;
    private final Map<UUID, Region> regions = new LinkedHashMap<>();

    public PropertiesRegionStorage(Path file) {
        this.file = file;
    }

    @Override
    public synchronized void load() {
        regions.clear();

        if (!Files.exists(file)) {
            return;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot read region storage: " + file, exception
            );
        }

        int count = Integer.parseInt(
                properties.getProperty("regions.count", "0")
        );

        for (int i = 0; i < count; i++) {
            String prefix = "regions." + i + ".";

            try {
                UUID id = UUID.fromString(required(properties, prefix + "id"));
                String name = required(properties, prefix + "name");
                UUID owner = UUID.fromString(
                        required(properties, prefix + "owner")
                );

                RegionType type = RegionType.valueOf(
                        required(properties, prefix + "type")
                );

                String world = required(properties, prefix + "world");

                RegionBounds bounds = new RegionBounds(
                        world,
                        integer(properties, prefix + "minX"),
                        integer(properties, prefix + "minY"),
                        integer(properties, prefix + "minZ"),
                        integer(properties, prefix + "maxX"),
                        integer(properties, prefix + "maxY"),
                        integer(properties, prefix + "maxZ")
                );

                String parentValue = properties.getProperty(
                        prefix + "parent", ""
                );

                UUID parent = parentValue.isBlank()
                        ? null : UUID.fromString(parentValue);

                Region region = new Region(
                        id, name, owner, type, bounds, parent
                );

                region.setPriority(integer(properties, prefix + "priority"));

                int memberCount = integer(properties, prefix + "members.count");

                for (int m = 0; m < memberCount; m++) {
                    String memberPrefix = prefix + "members." + m + ".";

                    UUID player = UUID.fromString(
                            required(properties, memberPrefix + "uuid")
                    );

                    RegionRole role = RegionRole.valueOf(
                            required(properties, memberPrefix + "role")
                    );

                    region.addMember(player, role);
                }

                for (RegionFlag flag : RegionFlag.values()) {
                    String value = properties.getProperty(
                            prefix + "flags." + flag.name()
                    );

                    if (value != null) {
                        region.setFlag(flag, Boolean.parseBoolean(value));
                    }
                }

                regions.put(id, region);

            } catch (RuntimeException exception) {
                throw new IllegalStateException(
                        "Invalid region entry at index " + i, exception
                );
            }
        }
    }

    @Override
    public synchronized void save() {
        Properties properties = new Properties();

        properties.setProperty(
                "regions.count", Integer.toString(regions.size())
        );

        int index = 0;

        for (Region region : regions.values()) {
            String prefix = "regions." + index + ".";

            properties.setProperty(prefix + "id", region.getId().toString());
            properties.setProperty(prefix + "name", region.getName());
            properties.setProperty(prefix + "owner", region.getOwnerId().toString());
            properties.setProperty(prefix + "type", region.getType().name());

            RegionBounds bounds = region.getBounds();

            properties.setProperty(prefix + "world", bounds.getWorld());
            properties.setProperty(prefix + "minX", Integer.toString(bounds.getMinX()));
            properties.setProperty(prefix + "minY", Integer.toString(bounds.getMinY()));
            properties.setProperty(prefix + "minZ", Integer.toString(bounds.getMinZ()));
            properties.setProperty(prefix + "maxX", Integer.toString(bounds.getMaxX()));
            properties.setProperty(prefix + "maxY", Integer.toString(bounds.getMaxY()));
            properties.setProperty(prefix + "maxZ", Integer.toString(bounds.getMaxZ()));

            properties.setProperty(
                    prefix + "parent",
                    region.getParentId() == null
                            ? "" : region.getParentId().toString()
            );

            properties.setProperty(
                    prefix + "priority",
                    Integer.toString(region.getPriority())
            );

            properties.setProperty(
                    prefix + "members.count",
                    Integer.toString(region.getMembers().size())
            );

            int memberIndex = 0;

            for (Map.Entry<UUID, RegionRole> member
                    : region.getMembers().entrySet()) {

                String memberPrefix =
                        prefix + "members." + memberIndex + ".";

                properties.setProperty(
                        memberPrefix + "uuid",
                        member.getKey().toString()
                );

                properties.setProperty(
                        memberPrefix + "role",
                        member.getValue().name()
                );

                memberIndex++;
            }

            for (RegionFlag flag : RegionFlag.values()) {
                Boolean value = region.getFlag(flag);

                if (value != null) {
                    properties.setProperty(
                            prefix + "flags." + flag.name(),
                            value.toString()
                    );
                }
            }

            index++;
        }

        Path parent = file.toAbsolutePath().getParent();

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Path temporary = file.resolveSibling(
                    file.getFileName() + ".tmp"
            );

            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "EldoriaRegions storage");
            }

            try {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporary,
                        file,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot save region storage: " + file, exception
            );
        }
    }

    @Override
    public synchronized void saveRegion(Region region) {
        regions.put(region.getId(), region);
        save();
    }

    @Override
    public synchronized void deleteRegion(UUID id) {
        regions.remove(id);
        save();
    }

    @Override
    public synchronized Collection<Region> getLoadedRegions() {
        return new ArrayList<>(regions.values());
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    "Missing storage property: " + key
            );
        }

        return value;
    }

    private static int integer(Properties properties, String key) {
        return Integer.parseInt(required(properties, key));
    }
}