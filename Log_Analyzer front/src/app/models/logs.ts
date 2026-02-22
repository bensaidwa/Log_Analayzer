export interface LogEntry {
  timestamp?: string;
  level?: string;
  thread?: string;
  classe?: string;
  message?: string;
  correlationId?: string;
  raw?: string;
  format?: string; 
}

export interface ParsedLog {
  filename: string;
  format: string;
  logId?: string;
  lines: LogEntry[];
}