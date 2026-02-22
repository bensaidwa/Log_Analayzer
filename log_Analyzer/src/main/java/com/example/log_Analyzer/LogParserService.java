package com.example.log_Analyzer;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses different log formats and extracts structured information.
 * Special handling: correlation ID ([cid=...]) is extracted from anywhere in the line (often at the end).
 */
@Service
public class LogParserService {

    public enum LogFormat {
        SPRING_BOOT,
        LOG4J,
        SYSLOG,
        NCSA_COMMON,
        UNKNOWN
    }

    private static final String MISSING = "N/A";
    private static final String UNKNOWN_LEVEL = "UNKNOWN";

    // Used to find [cid=...] anywhere in the line
    private static final Pattern CID_PATTERN = Pattern.compile("\\[cid=([^\\]]+)]");

    // ─── Main parsing patterns (without cid inside) ────────────────────────────────

    private static final Pattern LOG4J_PATTERN = Pattern.compile(
        "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,3})?)\\s+" +    // 1 timestamp
        "(INFO|WARN|WARNING|ERROR|DEBUG|TRACE)\\s+" +                            // 2 level
        "([\\w.$]+)\\s+" +                                                       // 3 logger name
        "[-:\\s]*(.*)$"                                                          // 4 message (everything after)
    );

    private static final Pattern SPRING_BOOT_PATTERN = Pattern.compile(
        "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{1,3})\\s+" +          // 1 timestamp
        "(INFO|WARN|WARNING|ERROR|DEBUG|TRACE)\\s+" +                            // 2 level
        "\\d+\\s+---\\s+\\[([^\\]]+)]\\s+" +                                     // 3 thread
        "([\\w.$]+)\\s+" +                                                       // 4 logger name
        "[:\\s]*(.*)$"                                                           // 5 message
    );

    private static final Pattern SYSLOG_PATTERN = Pattern.compile(
        "^(?:<\\d+>)?\\s*" +
        "([A-Za-z]{3}\\s+\\d{1,2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+" +
        "\\S+\\s+" +
        "([\\w\\-/]+)(?:\\[\\d+])?:\\s+" +
        "(.*)$"
    );

    private static final Pattern NCSA_COMMON_PATTERN = Pattern.compile(
        "^(\\S+)\\s+\\S+\\s+\\S+\\s+" +                // 1: IP
        "\\[([^\\]]+)]\\s+" +                          // 2: timestamp
        "\"([^\"]+)\"\\s+" +                           // 3: request
        "(\\d{3})\\s+" +                               // 4: status
        "(\\S+).*$"                                    // 5: bytes
    );

    public LogEntry parseLineToLogEntry(String line) {
        if (line == null || line.isBlank()) {
            return createUnknownEntry(line);
        }

        LogFormat format = detectFormat(line);
        LogEntry entry = new LogEntry();
        entry.setRaw(line);
        entry.setFormat(format.name());

        Matcher m;
        boolean matched = false;

        switch (format) {
            case SPRING_BOOT -> {
                m = SPRING_BOOT_PATTERN.matcher(line);
                if (m.matches()) {
                    entry.setTimestamp(m.group(1));
                    entry.setLevel(normalizeLevel(m.group(2)));
                    entry.setThread(m.group(3));
                    entry.setClasse(m.group(4));
                    entry.setMessage(m.group(5).trim());
                    matched = true;
                }
            }

            case LOG4J -> {
                m = LOG4J_PATTERN.matcher(line);
                if (m.matches()) {
                    entry.setTimestamp(m.group(1));
                    entry.setLevel(normalizeLevel(m.group(2)));
                    entry.setClasse(m.group(3));
                    entry.setThread(MISSING);
                    entry.setMessage(m.group(4).trim());
                    matched = true;
                }
            }

            case SYSLOG -> {
                m = SYSLOG_PATTERN.matcher(line);
                if (m.matches()) {
                    entry.setTimestamp(m.group(1));
                    entry.setLevel("INFO");
                    entry.setClasse(m.group(2));
                    entry.setThread(MISSING);
                    entry.setMessage(m.group(3).trim());
                    matched = true;
                }
            }

            case NCSA_COMMON -> {
                m = NCSA_COMMON_PATTERN.matcher(line);
                if (m.matches()) {
                    entry.setTimestamp(m.group(2));
                    entry.setLevel("INFO");
                    entry.setClasse("HTTP");
                    entry.setThread(MISSING);
                    String request = m.group(3);
                    String ip = m.group(1);
                    String status = m.group(4);
                    entry.setMessage(request + " → " + ip + " (" + status + ")");
                    matched = true;
                }
            }

            case UNKNOWN -> { /* fall through */ }
        }

        if (!matched) {
            entry.setLevel(UNKNOWN_LEVEL);
            entry.setClasse(MISSING);
            entry.setThread(MISSING);
            entry.setMessage(line.trim());
        }

        // Extract cid from ANYWHERE in the original line (this handles your case)
        entry.setCorrelationId(extractCid(line));

        return entry;
    }

    private String extractCid(String line) {
        if (line == null) return MISSING;
        Matcher m = CID_PATTERN.matcher(line);
        if (m.find()) {
            return m.group(1);
        }
        return MISSING;
    }

    private String normalizeLevel(String level) {
        return switch (level.toUpperCase(Locale.ROOT)) {
            case "WARNING" -> "WARN";
            default -> level;
        };
    }

    private LogEntry createUnknownEntry(String raw) {
        LogEntry e = new LogEntry();
        e.setRaw(raw);
        e.setFormat(LogFormat.UNKNOWN.name());
        e.setLevel(UNKNOWN_LEVEL);
        e.setThread(MISSING);
        e.setClasse(MISSING);
        e.setCorrelationId(extractCid(raw));
        e.setMessage(raw != null ? raw.trim() : "");
        return e;
    }

    private LogFormat detectFormat(String line) {
        if (line == null || line.isBlank()) return LogFormat.UNKNOWN;

        if (SPRING_BOOT_PATTERN.matcher(line).matches()) return LogFormat.SPRING_BOOT;
        if (LOG4J_PATTERN.matcher(line).matches())       return LogFormat.LOG4J;
        if (SYSLOG_PATTERN.matcher(line).matches())      return LogFormat.SYSLOG;
        if (NCSA_COMMON_PATTERN.matcher(line).matches()) return LogFormat.NCSA_COMMON;

        return LogFormat.UNKNOWN;
    }

    public ParsedLog parseLogFile(String filename, List<String> lines) {
        List<LogEntry> entries = new ArrayList<>();
        Map<LogFormat, Integer> count = new EnumMap<>(LogFormat.class);

        for (LogFormat f : LogFormat.values()) {
            count.put(f, 0);
        }

        for (String line : lines) {
            LogEntry e = parseLineToLogEntry(line);
            entries.add(e);
            LogFormat f = LogFormat.valueOf(e.getFormat());
            count.merge(f, 1, Integer::sum);
        }

        ParsedLog pl = new ParsedLog();
        pl.setFilename(filename);
        pl.setLines(entries);
        pl.setFormat(determineOverallFormat(count).name());
        return pl;
    }

    private LogFormat determineOverallFormat(Map<LogFormat, Integer> count) {
        return count.entrySet().stream()
                .filter(e -> e.getKey() != LogFormat.UNKNOWN)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(LogFormat.UNKNOWN);
    }
}