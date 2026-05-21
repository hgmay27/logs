package com.socialservices.loggenerator;

public class LogEvent {
    private String timestamp;
    private String level;
    private String thread;
    private String logger;
    private String worker;
    private String message;

    public LogEvent() {}

    public LogEvent(String timestamp, String level, String thread, String logger, String worker, String message) {
        this.timestamp = timestamp;
        this.level = level;
        this.thread = thread;
        this.logger = logger;
        this.worker = worker;
        this.message = message;
    }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getThread() { return thread; }
    public void setThread(String thread) { this.thread = thread; }

    public String getLogger() { return logger; }
    public void setLogger(String logger) { this.logger = logger; }

    public String getWorker() { return worker; }
    public void setWorker(String worker) { this.worker = worker; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
