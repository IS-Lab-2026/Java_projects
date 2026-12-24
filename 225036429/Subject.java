package com.studymate.model;

public class Subject {
    private int id;
    private String name;
    private String code;
    private String lecturer;
    private String color;

    public Subject(int id, String name, String code, String lecturer, String color) {
        this.id = id; this.name = name; this.code = code;
        this.lecturer = lecturer; this.color = color;
    }
    public Subject(String name, String code, String lecturer, String color) {
        this(0, name, code, lecturer, color);
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getLecturer() { return lecturer; }
    public String getColor() { return color; }
    @Override public String toString() { return name; }
}
