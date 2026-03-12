package com.user_service.model;

public class NotificationEvent {

    private String type;
    private String message;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationEvent(String type, String message) {
        this.type = type;
        this.message = message;
    }

    @Override
    public String toString() {
        return "NotificationEvent{" +
                "type='" + type + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
