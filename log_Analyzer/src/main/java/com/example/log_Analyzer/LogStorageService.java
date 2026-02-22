package com.example.log_Analyzer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.util.*;

@Service
public class LogStorageService {

    private static final Path UPLOADS_DIR = Paths.get("uploads");
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Load all parsed logs from uploads/*.parsed.json
     */
    public List<ParsedLog> getAllLogs() {

        List<ParsedLog> logs = new ArrayList<>();

        if (!Files.exists(UPLOADS_DIR)) {
            return logs;
        }

        try (DirectoryStream<Path> stream =
                     Files.newDirectoryStream(UPLOADS_DIR, "*.parsed.json")) {

            for (Path path : stream) {
                ParsedLog parsedLog = mapper.readValue(path.toFile(), ParsedLog.class);
                logs.add(parsedLog);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load parsed logs", e);
        }

        return logs;
    }

    /**
     * Save a single parsed log into uploads/*.parsed.json
     */
    public void saveParsedLog(ParsedLog parsedLog) {
        try {
            // create uploads folder if not exists
            Files.createDirectories(UPLOADS_DIR);

            // file name = logId_originalFilename.parsed.json
            String filename = parsedLog.getLogId() + "_" + parsedLog.getFilename() + ".parsed.json";
            Path path = UPLOADS_DIR.resolve(filename);

            // write JSON with pretty printing
            mapper.writerWithDefaultPrettyPrinter()
                  .writeValue(path.toFile(), parsedLog);

        } catch (Exception e) {
            throw new RuntimeException("Failed to save parsed log", e);
        }
    }
}
