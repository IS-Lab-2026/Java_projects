/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class WaterReport {
    private int id;
    private String problemType;   // e.g., Water Shortage, Leaking Pipe, Broken Pipe
    private String location;
    private String description;
    private String status;        // Pending, In Progress, Resolved
    private String dateReported;

    public WaterReport(int id, String problemType, String location, String description, String status, String dateReported) {
        this.id = id;
        this.problemType = problemType;
        this.location = location;
        this.description = description;
        this.status = status;
        this.dateReported = dateReported;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProblemType() { return problemType; }
    public void setProblemType(String problemType) { this.problemType = problemType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDateReported() { return dateReported; }
    public void setDateReported(String dateReported) { this.dateReported = dateReported; }
}

