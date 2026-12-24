package com.notes.model;

/**
 * Domain model representing a user's notes and their generated summary.
 */
public class Note {

    private long id;
    private long userId;
    private String title;
    private String content;
    private String summary;
    private String createdAt;

    public Note() {
        this(0L, 0L, "", "", "", "");
    }

    public Note(long userId, String content) {
        this(0L, userId, deriveTitle(content), content, "", "");
    }

    public Note(long id, long userId, String title, String content, String summary, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title != null ? title : "";
        this.content = content != null ? content : "";
        this.summary = summary != null ? summary : "";
        this.createdAt = createdAt != null ? createdAt : "";
    }

    public static String deriveTitle(String content) {
        if (content == null || content.isBlank()) {
            return "Untitled Note";
        }
        String firstLine = content.trim().split("\\R", 2)[0].trim();
        if (firstLine.length() > 40) {
            return firstLine.substring(0, 37) + "...";
        }
        return firstLine;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "";
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content != null ? content : "";
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary != null ? summary : "";
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt != null ? createdAt : "";
    }

    public void clear() {
        this.id = 0L;
        this.title = "";
        this.content = "";
        this.summary = "";
        this.createdAt = "";
    }

    @Override
    public String toString() {
        return title.isBlank() ? deriveTitle(content) : title;
    }
}
