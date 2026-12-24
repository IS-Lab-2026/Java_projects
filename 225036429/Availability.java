package com.studymate.model;

public class Availability {
    private int id;
    private String label, date, startTime, endTime, kind, notes;
    public Availability(int id, String label, String date, String startTime, String endTime, String kind, String notes) {
        this.id=id; this.label=label; this.date=date; this.startTime=startTime; this.endTime=endTime; this.kind=kind; this.notes=notes;
    }
    public Availability(String label, String date, String startTime, String endTime, String kind, String notes) {
        this(0,label,date,startTime,endTime,kind,notes);
    }
    public int getId(){return id;} public String getLabel(){return label;} public String getDate(){return date;}
    public String getStartTime(){return startTime;} public String getEndTime(){return endTime;}
    public String getKind(){return kind;} public String getNotes(){return notes;}
}
