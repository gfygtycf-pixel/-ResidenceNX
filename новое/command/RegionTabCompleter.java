
package me.eldoria.regions.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class RegionTabCompleter {

    private static final List<String> COMMANDS = Arrays.asList(
            "help",
            "pos1",
            "pos2",
            "selection",
            "sel",
            "clear",
            "create",
            "delete",
            "info"
    );

    public List<String> complete(String[] args) {
        if (args == null || args.length == 0) {
            return new ArrayList<>(COMMANDS);
        }

        if (args.length == 1) {
            return filter(COMMANDS, args[0]);
        }

        String command = args[0].toLowerCase(Locale.ROOT);

        switch (command) {
            case "create":
            case "delete":
            case "info":
                return Collections.emptyList();

            default:
                return Collections.emptyList();
        }
    }

    private List<String> filter(List<String> values, String input) {
        String prefix = input == null
                ? ""
                : input.toLowerCase(Locale.ROOT);

        List<String> result = new ArrayList<>();

        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                result.add(value);
            }
        }

        return result;
    }
}
