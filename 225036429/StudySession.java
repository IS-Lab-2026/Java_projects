package com.studymate.model;

public class StudySession {
    private int id;
    private Integer assignmentId;
    private String title, date, startTime, endTime;
    private boolean completed;
    public StudySession(int id, Integer assignmentId, String title, String date, String startTime, String endTime, boolean completed) {
        this.id=id; this.assignmentId=assignmentId; this.title=title; this.date=date;
        this.startTime=startTime; this.endTime=endTime; this.completed=completed;
    }
    public int getId(){return id;} public Integer getAssignmentId(){return assignmentId;}
    public String getTitle(){return title;} public String getDate(){return date;}
    public String getStartTime(){return startTime;} public String getEndTime(){return endTime;}
    public boolean isCompleted(){return completed;}
}
