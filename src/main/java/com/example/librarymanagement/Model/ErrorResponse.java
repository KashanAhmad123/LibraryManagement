package com.example.librarymanagement.Model;

import java.time.LocalDateTime;

public class ErrorResponse {

    private int STATUS;

    public int getSTATUS() {
        return STATUS;
    }

    public void setSTATUS(int STATUS) {
        this.STATUS = STATUS;
    }

    public ErrorResponse(int STATUS, String message) {
        this.STATUS = STATUS;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimeRec() {
        return timeRec;
    }

    public void setTimeRec(LocalDateTime timeRec) {
        this.timeRec = timeRec;
    }

    private String message;
    private LocalDateTime timeRec;
}
