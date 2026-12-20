package com.example.myapplication;

public class ApiPost {

    private int userId;
    private int id;
    private String title;
    private String body;

    public ApiPost(int userId, int id, String title, String body) {
        this.userId = userId;
        this.id = id;
        this.title = title;
        this.body = body;
    }

    public ApiPost(String title, String body) {
        this(1, 0, title, body);
    }

    public int getUserId() {
        return userId;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }
}
