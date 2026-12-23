package me.eldoria.regions.market;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;
import java.util.UUID;

public final class PropertiesRegionMarketStorage
        implements RegionMarketStorage {

    private final Path file;

    public PropertiesRegionMarketStorage(Path file) {
        this.file = file;
    }

    @Override
    public synchronized Collection<RegionListing> load() {
        Collection<RegionListing> result = new ArrayList<>();

        if (!Files.exists(file)) {
            return result;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot load market storage", exception
            );
        }

        int count = Integer.parseInt(
                properties.getProperty("listings.count", "0")
        );

        for (int i = 0; i < count; i++) {
            String prefix = "listings." + i + ".";

            try {
                UUID id = UUID.fromString(required(properties, prefix + "id"));
                UUID regionId = UUID.fromString(
                        required(properties, prefix + "region")
                );
                UUID sellerId = UUID.fromString(
                        required(properties, prefix + "seller")
                );

                long price = Long.parseLong(
                        required(properties, prefix + "price")
                );

                long createdAt = Long.parseLong(
                        required(properties, prefix + "createdAt")
                );

                result.add(new RegionListing(
                        id, regionId, sellerId, price, createdAt
                ));

            } catch (RuntimeException exception) {
                throw new IllegalStateException(
                        "Invalid market listing at index " + i,
                        exception
                );
            }
        }

        return result;
    }

    @Override
    public synchronized void save(Collection<RegionListing> listings) {
        Properties properties = new Properties();

        properties.setProperty(
                "listings.count",
                Integer.toString(listings.size())
        );

        int index = 0;

        for (RegionListing listing : listings) {
            String prefix = "listings." + index + ".";

            properties.setProperty(prefix + "id",
                    listing.getId().toString());

            properties.setProperty(prefix + "region",
                    listing.getRegionId().toString());

            properties.setProperty(prefix + "seller",
                    listing.getSellerId().toString());

            properties.setProperty(prefix + "price",
                    Long.toString(listing.getPrice()));

            properties.setProperty(prefix + "createdAt",
                    Long.toString(listing.getCreatedAt()));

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
                properties.store(output, "EldoriaRegions market");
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
                    "Cannot save market storage", exception
            );
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing property: " + key
            );
        }

        return value;
    }
}