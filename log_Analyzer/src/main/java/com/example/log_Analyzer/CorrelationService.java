package com.example.log_Analyzer;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CorrelationService {

    private String normalizeCorrelationId(String cid) {
        if (cid == null || cid.isBlank() || cid.equalsIgnoreCase("N/A")) {
            return "SANS_ID";
        }
        return cid;
    }

    public Map<String, List<LogEntry>> groupByCorrelationId(List<ParsedLog> allLogs) {
        Map<String, List<LogEntry>> groups = new HashMap<>();
        for (ParsedLog logFile : allLogs) {
            if (logFile.getLines() == null) continue;
            for (LogEntry log : logFile.getLines()) {
                String cid = normalizeCorrelationId(log.getCorrelationId());
                groups.computeIfAbsent(cid, k -> new ArrayList<>()).add(log);
            }
        }
        return groups;
    }

    public List<String> getAllCorrelationIds(List<ParsedLog> allLogs) {
        return new ArrayList<>(groupByCorrelationId(allLogs).keySet());
    }

    public List<LogEntry> getLogsByCorrelationId(List<ParsedLog> allLogs, String correlationId) {
        Map<String, List<LogEntry>> groups = groupByCorrelationId(allLogs);
        String normalizedId = normalizeCorrelationId(correlationId);
        return groups.getOrDefault(normalizedId, Collections.emptyList());
    }
}
