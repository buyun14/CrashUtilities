package com.darkere.crashutils;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Server side configuration, stored in {@code config/crashutilities-server.toml}.
 * <p>
 * Fabric has no config API, so this is a small self contained TOML reader/writer that keeps
 * the file layout (and therefore existing config files) identical to the NeoForge build.
 */
public class ServerConfig {
    static final String DEFAULT_CLEAR_TITLE = "ITEMCLEAR INCOMING!";
    static final String DEFAULT_CLEAR_WARNING = "ITEMCLEAR IN % SECONDS";

    private static final String FILE_NAME = "crashutilities-server.toml";

    private final Path path;
    private final Map<String, String> sectionComments = new LinkedHashMap<>();
    private final Map<String, List<Entry>> sections = new LinkedHashMap<>();
    private String currentSection = "";

    private static final class Entry {
        final String key;
        final String comment;
        final Object defaultValue;
        Object value;

        Entry(String key, String comment, Object defaultValue) {
            this.key = key;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }
    }

    /**
     * Handle to a single config value.
     */
    public final class Val<T> {
        private final Entry entry;

        private Val(Entry entry) {
            this.entry = entry;
        }

        @SuppressWarnings("unchecked")
        public T get() {
            return (T) entry.value;
        }

        public void set(T value) {
            entry.value = value;
        }
    }

    private Val<Boolean> enabled;
    private Val<Integer> timer;
    private Val<Integer> maximum;
    private Val<String> warnings;
    private Val<Boolean> title;
    private Val<String> titletext;
    private Val<String> warningtext;
    private Val<Integer> memoryLogTimer;
    private Val<Integer> memoryWarnDelta;
    private Val<Integer> memoryTimer;
    private Val<Boolean> memoryChecker;
    private Val<Boolean> heapDump;
    private Val<Integer> chunkExpire;
    private Val<Boolean> shouldChunksExpire;

    ServerConfig() {
        this.path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

        section("Item Clear", "Check Every <timer>  minutes how many items are loaded. If there are more than <maximum>. Then Remove All Items. Configs are reloaded on world reload and clear");
        enabled = bool("enabled", false, "Enable regular ItemClear");
        timer = integer("timer", 30, "Waiting time between Checks in Minutes");
        maximum = integer("maximum", 1000, "Do a clear if there are more than X items");
        warnings = string("warnings", "5,20", "Chat warning, Comma separated, in seconds");
        title = bool("title", true, "Run a Title command on first warning");
        titletext = string("titletext", DEFAULT_CLEAR_TITLE, "Text to display in TitleCommand");
        warningtext = string("warningtext", DEFAULT_CLEAR_WARNING, "Text to Display in Chat when Item. First % will be replaced by Value. In red, encased in [=== ");

        section("Memory Checker", "Adds a Memory checker that reads currently used Memory. A command that reads out the last logged memory values, and a warning in logs when large amounts of memory get used in a small amount of time");
        memoryChecker = bool("enabled", false, "Enable the Memory checker");
        memoryTimer = integer("timer", 5, "Check memory every (in seconds)");
        memoryLogTimer = integer("timer", 30, "Time between Memory Checks that will get saved for display(in seconds)");
        memoryWarnDelta = integer("threshold", 1000, "Threshold at which the Memory checker will display a warning in the Log (in MB)");
        heapDump = bool("heapdump", false, "Run /spark heapdump when memory fills up more than 95 % the first time. This value gets set to false if this occurs");

        section("Ftb Chunks", null);
        shouldChunksExpire = bool("enabled", false, "If Ftb chunks is installed enable automatic purge of loaded chunks for people who have not been online for some amount of days. (Note LOADED not Claimed Chunks)");
        chunkExpire = integer("days", 7, "Number of days after which a players chunks will be unloaded. Warning! This relies on the modify date of the player data file. ");
    }

    private void section(String name, String comment) {
        currentSection = name;
        sections.computeIfAbsent(name, k -> new ArrayList<>());
        if (comment != null) sectionComments.put(name, comment);
    }

    private <T> Val<T> register(String key, T defaultValue, String comment) {
        Entry entry = new Entry(key, comment, defaultValue);
        sections.computeIfAbsent(currentSection, k -> new ArrayList<>()).add(entry);
        return new Val<>(entry);
    }

    private Val<Boolean> bool(String key, boolean defaultValue, String comment) {
        return register(key, defaultValue, comment);
    }

    private Val<Integer> integer(String key, int defaultValue, String comment) {
        return register(key, defaultValue, comment);
    }

    private Val<String> string(String key, String defaultValue, String comment) {
        return register(key, defaultValue, comment);
    }

    public Path getPath() {
        return path;
    }

    /**
     * (Re)reads the config file. Missing keys keep their default value.
     */
    public void load() {
        Map<String, Map<String, Object>> parsed = new LinkedHashMap<>();
        if (Files.exists(path)) {
            try {
                parse(Files.readAllLines(path, StandardCharsets.UTF_8), parsed);
            } catch (IOException e) {
                CrashUtils.LOGGER.error("Could not read " + path, e);
            }
        }

        sections.forEach((sectionName, entries) -> {
            Map<String, Object> values = parsed.get(sectionName);
            for (Entry entry : entries) {
                Object value = values == null ? null : values.get(entry.key);
                entry.value = coerce(value, entry.defaultValue);
            }
        });

        if (!Files.exists(path)) {
            save();
        }
    }

    private static Object coerce(Object value, Object defaultValue) {
        if (value == null) return defaultValue;
        if (defaultValue instanceof Integer && value instanceof Number n) return n.intValue();
        if (defaultValue instanceof Boolean && value instanceof Boolean) return value;
        if (defaultValue instanceof String && value instanceof String) return value;
        return defaultValue;
    }

    private static void parse(List<String> lines, Map<String, Map<String, Object>> out) {
        String section = "";
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                out.computeIfAbsent(section, k -> new LinkedHashMap<>());
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            String key = line.substring(0, eq).trim();
            String value = line.substring(eq + 1).trim();
            out.computeIfAbsent(section, k -> new LinkedHashMap<>()).put(key, parseValue(value));
        }
    }

    private static Object parseValue(String value) {
        if (value.equalsIgnoreCase("true")) return Boolean.TRUE;
        if (value.equalsIgnoreCase("false")) return Boolean.FALSE;
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            return unescape(value.substring(1, value.length() - 1));
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ignored) {
            return value;
        }
    }

    private static String unescape(String in) {
        StringBuilder sb = new StringBuilder(in.length());
        for (int i = 0; i < in.length(); i++) {
            char c = in.charAt(i);
            if (c == '\\' && i + 1 < in.length()) {
                char next = in.charAt(++i);
                switch (next) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'r' -> sb.append('\r');
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    default -> sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String escape(String in) {
        return in.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public void save() {
        StringBuilder sb = new StringBuilder();
        sections.forEach((sectionName, entries) -> {
            String comment = sectionComments.get(sectionName);
            if (comment != null) writeComment(sb, comment, "");
            sb.append('[').append(sectionName).append("]\n");
            for (Entry entry : entries) {
                if (entry.comment != null) writeComment(sb, entry.comment, "    ");
                sb.append("    ").append(entry.key).append(" = ").append(format(entry.value)).append('\n');
            }
            sb.append('\n');
        });
        try {
            Path parent = path.getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            CrashUtils.LOGGER.error("Could not write " + path, e);
        }
    }

    private static void writeComment(StringBuilder sb, String comment, String indent) {
        for (String line : comment.split("\n")) {
            sb.append(indent).append("# ").append(line).append('\n');
        }
    }

    private static String format(Object value) {
        if (value instanceof String s) return "\"" + escape(s) + "\"";
        return String.valueOf(value);
    }

    public boolean getEnabled() {
        return Boolean.TRUE.equals(enabled.get());
    }

    public int getTimer() {
        return timer.get();
    }

    public int getMaximum() {
        return maximum.get();
    }

    public List<Integer> getWarnings() {
        List<Integer> ints = new ArrayList<>();
        String raw = warnings.get();
        if (raw == null) return ints;
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            try {
                ints.add(Integer.parseInt(trimmed));
            } catch (NumberFormatException ignored) {
                // skip malformed entries
            }
        }
        return ints;
    }

    public boolean getTitle() {
        return Boolean.TRUE.equals(title.get());
    }

    public String getWarningText() {
        return warningtext.get();
    }

    public String getTitleText() {
        return titletext.get();
    }

    public int getMemoryLogTimer() {
        return memoryLogTimer.get();
    }

    public int getMemoryWarnDelta() {
        return memoryWarnDelta.get();
    }

    public int getMemoryTimer() {
        return memoryTimer.get();
    }

    public boolean getMemoryChecker() {
        return Boolean.TRUE.equals(memoryChecker.get());
    }

    public boolean getHeapDump() {
        return Boolean.TRUE.equals(heapDump.get());
    }

    public void disableHeapDump() {
        heapDump.set(false);
        save();
    }

    public boolean shouldChunksExpire() {
        return Boolean.TRUE.equals(shouldChunksExpire.get());
    }

    public int getExpireTimeInDays() {
        return chunkExpire.get();
    }
}
