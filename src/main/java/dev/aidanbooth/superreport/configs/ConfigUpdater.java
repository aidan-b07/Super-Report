package dev.aidanbooth.superreport.configs;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Adds sections from newer versions to an existing config.yml. They're put in as text, because saving
// through Bukkit wipes the comments on older servers
public final class ConfigUpdater {

    // Every byte is one character, so whatever is already in the file is written back exactly as it was
    private static final Charset BYTES = StandardCharsets.ISO_8859_1;

    private ConfigUpdater() {
    }

    // Copies parent.key from the default config if the file doesn't have it, placed after its sibling. True if it was added
    public static boolean addSection(File file, InputStream defaults, String parent, String key, String after) throws IOException {
        String current = new String(Files.readAllBytes(file.toPath()), BYTES);
        String updated = addSection(current, read(defaults), parent, key, after);
        if (updated.equals(current)) return false;

        // Written next to it first, so a crash halfway can't leave half a config
        Path temp = new File(file.getParentFile(), file.getName() + ".tmp").toPath();
        Files.write(temp, updated.getBytes(BYTES));
        Files.move(temp, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    // Gives the text back unchanged if there's nothing to add, or it can't be added safely
    static String addSection(String current, String defaults, String parent, String key, String after) {
        YamlConfiguration before = parse(current);
        if (before == null || !before.isConfigurationSection(parent) || before.contains(parent + "." + key)) return current;

        List<String> lines = lines(current);
        int parentLine = find(lines, parent, 0, lines.size(), 0);
        if (parentLine < 0) return current;
        int parentEnd = end(lines, parentLine);
        int first = nextContent(lines, parentLine + 1);
        if (first >= parentEnd) return current;
        int indent = indent(lines.get(first));

        int sibling = find(lines, after, parentLine + 1, parentEnd, indent);
        int insertAt = sibling < 0 ? parentEnd : end(lines, sibling);

        List<String> section = section(lines(defaults), parent, key, indent);
        section.add(0, "");
        lines.addAll(insertAt, section);
        String updated = String.join(current.contains("\r\n") ? "\r\n" : "\n", lines);
        return onlyAdds(before, parse(updated), parent + "." + key) ? updated : current;
    }

    // The section's lines with the comments above it, moved across to match the file's own indent
    private static List<String> section(List<String> defaults, String parent, String key, int indent) {
        int parentLine = find(defaults, parent, 0, defaults.size(), 0);
        int own = indent(defaults.get(nextContent(defaults, parentLine + 1)));
        int start = find(defaults, key, parentLine + 1, end(defaults, parentLine), own);
        int end = end(defaults, start);
        while (defaults.get(start - 1).trim().startsWith("#")) start--;

        List<String> section = new ArrayList<>();
        for (String line : defaults.subList(start, end)) {
            section.add(line.trim().isEmpty() ? "" : spaces(indent) + line.substring(own));
        }
        return section;
    }

    // Everything that was there must read the same afterwards
    private static boolean onlyAdds(YamlConfiguration before, YamlConfiguration after, String added) {
        if (after == null || !after.isConfigurationSection(added)) return false;
        after.set(added, null);
        if (!before.getKeys(true).equals(after.getKeys(true))) return false;
        for (String key : before.getKeys(true)) {
            if (!before.isConfigurationSection(key) && !String.valueOf(before.get(key)).equals(String.valueOf(after.get(key)))) return false;
        }
        return true;
    }

    private static int find(List<String> lines, String key, int from, int to, int indent) {
        for (int i = from; i < to; i++) {
            if (indent(lines.get(i)) == indent && lines.get(i).trim().matches(key + ":(\\s.*)?")) return i;
        }
        return -1;
    }

    // The line after the section's last setting. Comments below that belong to whatever comes next
    private static int end(List<String> lines, int start) {
        int end = start + 1;
        for (int i = nextContent(lines, start + 1); i < lines.size(); i = nextContent(lines, i + 1)) {
            if (indent(lines.get(i)) <= indent(lines.get(start))) break;
            end = i + 1;
        }
        return end;
    }

    private static int nextContent(List<String> lines, int from) {
        while (from < lines.size() && (lines.get(from).trim().isEmpty() || lines.get(from).trim().startsWith("#"))) from++;
        return from;
    }

    private static int indent(String line) {
        int indent = 0;
        while (indent < line.length() && line.charAt(indent) == ' ') indent++;
        return indent;
    }

    private static String spaces(int count) {
        char[] spaces = new char[count];
        Arrays.fill(spaces, ' ');
        return new String(spaces);
    }

    private static List<String> lines(String text) {
        return new ArrayList<>(Arrays.asList(text.split("\r?\n", -1)));
    }

    private static YamlConfiguration parse(String text) {
        YamlConfiguration config = new YamlConfiguration();
        try {
            // Back to real characters, as YAML refuses some of the single bytes that make up symbols and emoji
            config.loadFromString(new String(text.getBytes(BYTES), StandardCharsets.UTF_8));
            return config;
        } catch (InvalidConfigurationException e) {
            return null;
        }
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        for (int read = in.read(buffer); read != -1; read = in.read(buffer)) out.write(buffer, 0, read);
        return new String(out.toByteArray(), BYTES);
    }
}
