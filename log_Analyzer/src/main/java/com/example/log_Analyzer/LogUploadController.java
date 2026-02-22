package com.example.log_Analyzer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.*;
import java.nio.file.*;
import java.util.*;
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class LogUploadController {

    private static final String UPLOAD_DIR = "uploads/";
    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;
    private static final int MAX_FILES = 10;

    @Autowired private LogParserService logParserService;
    @Autowired private LogStorageService logStorageService;

    // ✅ READ ONLY from uploads
    @GetMapping("/logs")
    public ResponseEntity<List<ParsedLog>> getLogs() {
        return ResponseEntity.ok(logStorageService.getAllLogs());
    }

    // Upload
    @PostMapping("/files/upload")
    public ResponseEntity<?> uploadFiles(@RequestParam("files") MultipartFile[] files) {

        List<ParsedLog> parsedLogs = new ArrayList<>();

        for (MultipartFile file : files) {

            String fileName = file.getOriginalFilename();

            // read file
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(file.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Failed to read file");
            }

            // parse
            ParsedLog parsedLog =
                    logParserService.parseLogFile(fileName, lines);

            parsedLog.setLogId(UUID.randomUUID().toString());

            // save raw file
            try {
                Files.createDirectories(Paths.get(UPLOAD_DIR));
                Path rawPath = Paths.get(
                        UPLOAD_DIR, parsedLog.getLogId() + "_" + fileName);
                Files.write(rawPath, String.join("\n", lines).getBytes());
            } catch (IOException e) {
                return ResponseEntity.status(500).body("Failed to save raw file");
            }

            // 🔥 SAVE PARSED JSON
            logStorageService.saveParsedLog(parsedLog);

            parsedLogs.add(parsedLog);
        }

        return ResponseEntity.ok(parsedLogs);
    }
}
