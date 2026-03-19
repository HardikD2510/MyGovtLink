package com.example.mygovtlink;

public class Alert {
    private int id;
    private String title;
    private String message;
    private String type;
    private String time;

    public Alert() {}

    public Alert(int id, String title, String message, String type, String time) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.time = time;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
