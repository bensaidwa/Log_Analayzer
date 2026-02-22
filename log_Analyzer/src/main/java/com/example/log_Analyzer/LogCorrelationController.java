package com.example.log_Analyzer;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins ="http://localhost:4200")
public class LogCorrelationController {

    private final LogStorageService logStorageService;
    private final CorrelationService correlationService;

    @Autowired
    public LogCorrelationController(LogStorageService logStorageService, CorrelationService correlationService) {
        this.logStorageService = logStorageService;
        this.correlationService = correlationService;
    }

    // GET list of all correlation IDs
    @GetMapping("/correlations")
    public List<String> getAllCorrelationIds() {
        List<ParsedLog> allLogs = logStorageService.getAllLogs();
        return correlationService.getAllCorrelationIds(allLogs);
    }

    // GET logs for a specific correlation ID
    @GetMapping("/correlations/{id}")
    public List<LogEntry> getLogsByCorrelationId(@PathVariable("id") String id) {
        List<ParsedLog> allLogs = logStorageService.getAllLogs();
        return correlationService.getLogsByCorrelationId(allLogs, id);
    }
}
