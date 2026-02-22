package com.example.log_Analyzer;

public class LogEntry {
    private String timestamp;
    private String level;
    private String thread;
    private String classe;
    private String message;
    private String correlationId;
    private String raw;
    private String format; 

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getThread() { return thread; }
    public void setThread(String thread) { this.thread = thread; }

    public String getClasse() { return classe; }
    public void setClasse(String classe) { this.classe = classe; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public String getRaw() { return raw; }
    public void setRaw(String raw) { this.raw = raw; }
    
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
}