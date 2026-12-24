package isensehostility.crustaceans.fabric;

import com.mojang.logging.LogUtils;
import isensehostility.crustaceans.config.CrustaceansConfig;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import org.slf4j.Logger;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adds the options that a new version of the mod brings to the config file of an older one, before
 * Balm reads it. On Fabric, Balm takes a missing option for a damaged file: it logs an error for each
 * and starts a new file. Everything already in the file stays as it is, and a file that is damaged for
 * real is still left to Balm.
 */
final class FabricConfigUpgrade {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Pattern CATEGORY = Pattern.compile("\\s*\\[\\s*(\\w+)\\s*]\\s*(#.*)?");
    private static final Pattern OPTION = Pattern.compile("\\s*(\\w+)\\s*=.*");

    private FabricConfigUpgrade() {
    }

    /** Adds the missing options with their defaults. Without a file there is nothing to do: Balm writes a new one. */
    static void addMissingOptions(Path file) {
        if (!Files.exists(file)) {
            return;
        }
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(file));
            List<String> added = new ArrayList<>();
            CrustaceansConfig defaults = new CrustaceansConfig();
            for (Field category : options(CrustaceansConfig.class)) {
                addMissingOptions(lines, category.getName(), category.get(defaults), added);
            }
            if (!added.isEmpty()) {
                Files.write(file, lines);
                LOGGER.info("Added new options to {}: {}", file.getFileName(), String.join(", ", added));
            }
        } catch (IOException | IllegalAccessException e) {
            LOGGER.warn("Could not look for missing options in {}", file, e);
        }
    }

    private static void addMissingOptions(List<String> lines, String category, Object defaults, List<String> added) throws IllegalAccessException {
        // Find the category, what it has, and the line after its last option.
        List<String> present = new ArrayList<>();
        int end = -1;
        boolean inside = false;
        for (int i = 0; i < lines.size(); i++) {
            Matcher header = CATEGORY.matcher(lines.get(i));
            Matcher option = OPTION.matcher(lines.get(i));
            if (header.matches()) {
                inside = header.group(1).equals(category);
                end = inside ? i + 1 : end;
            } else if (inside && option.matches()) {
                present.add(option.group(1));
                end = i + 1;
            }
        }

        List<String> missing = new ArrayList<>();
        for (Field option : options(defaults.getClass())) {
            if (!present.contains(option.getName())) {
                missing.add("");
                Comment comment = option.getAnnotation(Comment.class);
                if (comment != null) {
                    missing.add("# " + comment.value());
                }
                missing.add(option.getName() + " = " + option.get(defaults));
                added.add(category + "." + option.getName());
            }
        }
        if (missing.isEmpty()) {
            return;
        }
        if (end < 0) {
            lines.add("");
            lines.add("[" + category + "]");
            end = lines.size();
        }
        lines.addAll(end, missing);
    }

    /** The public fields that hold options (or categories of them). */
    private static List<Field> options(Class<?> type) {
        List<Field> result = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isPublic(field.getModifiers()) && !Modifier.isStatic(field.getModifiers())) {
                result.add(field);
            }
        }
        return result;
    }
}
