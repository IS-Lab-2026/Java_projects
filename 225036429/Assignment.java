package com.studymate.model;

public class Assignment {
    private int id;
    private Integer subjectId;
    private String title, description, dueDate, priority;
    private double estimatedHours;
    private boolean completed;

    public Assignment(int id, Integer subjectId, String title, String description,
            String dueDate, double estimatedHours, String priority, boolean completed) {
        this.id=id; this.subjectId=subjectId; this.title=title; this.description=description;
        this.dueDate=dueDate; this.estimatedHours=estimatedHours; this.priority=priority; this.completed=completed;
    }
    public Assignment(Integer subjectId, String title, String description, String dueDate,
            double estimatedHours, String priority, boolean completed) {
        this(0, subjectId, title, description, dueDate, estimatedHours, priority, completed);
    }
    public int getId(){return id;} public Integer getSubjectId(){return subjectId;}
    public String getTitle(){return title;} public String getDescription(){return description;}
    public String getDueDate(){return dueDate;} public double getEstimatedHours(){return estimatedHours;}
    public String getPriority(){return priority;} public boolean isCompleted(){return completed;}
    public void setId(int id){this.id=id;} public void setCompleted(boolean value){completed=value;}
    @Override public String toString(){return title;}
}
