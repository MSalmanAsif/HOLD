package com.example.hold;

public class CapsuleItem {
    public final long id;
    public final String packageName;
    public final String appName;
    public final String title;
    public final String body;
    public final long timestamp;

    public CapsuleItem(long id, String packageName, String appName, String title, String body, long timestamp) {
        this.id = id;
        this.packageName = packageName;
        this.appName = appName;
        this.title = title;
        this.body = body;
        this.timestamp = timestamp;
    }
}