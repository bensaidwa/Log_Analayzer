package com.example.log_Analyzer;

import java.util.List;

public class ParsedLog {
    private String filename;
    private String format;
    private String logId;
    private List<LogEntry> lines;

  
    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public List<LogEntry> getLines() { return lines; }
    public void setLines(List<LogEntry> lines) { this.lines = lines; }
}