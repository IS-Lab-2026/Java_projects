package com.mycompany.clubconnect;

import java.io.Serializable;
import java.util.Objects;

public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String category;
    private String mission;
    private String meetingSchedule;
    private String leaderPassword;
    private boolean active;

    public Club(String id,
                String name,
                String category,
                String mission,
                String meetingSchedule,
                String leaderPassword,
                boolean active) {
        this.id = Objects.requireNonNull(id, "Club ID cannot be null").trim();
        this.name = Objects.requireNonNull(name, "Club name cannot be null").trim();
        this.category = Objects.requireNonNull(category, "Category cannot be null").trim();
        this.mission = Objects.requireNonNull(mission, "Mission cannot be null").trim();
        this.meetingSchedule = Objects.requireNonNull(meetingSchedule, "Meeting schedule cannot be null").trim();
        if (leaderPassword == null || leaderPassword.trim().isEmpty()) {
            this.leaderPassword = "admin123";
        } else {
            this.leaderPassword = leaderPassword.trim();
        }
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            this.category = category.trim();
        }
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        if (mission != null && !mission.trim().isEmpty()) {
            this.mission = mission.trim();
        }
    }

    public String getMeetingSchedule() {
        return meetingSchedule;
    }

    public void setMeetingSchedule(String meetingSchedule) {
        if (meetingSchedule != null && !meetingSchedule.trim().isEmpty()) {
            this.meetingSchedule = meetingSchedule.trim();
        }
    }

    public String getLeaderPassword() {
        return leaderPassword;
    }

    public void setLeaderPassword(String leaderPassword) {
        if (leaderPassword != null && !leaderPassword.trim().isEmpty()) {
            this.leaderPassword = leaderPassword.trim();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean verifyPassword(String candidatePassword) {
        return candidatePassword != null && this.leaderPassword.equals(candidatePassword);
    }

    @Override
    public String toString() {
        return active ? name + " (" + category + ")" : name + " (" + category + ") [Inactive]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Club)) {
            return false;
        }
        Club other = (Club) o;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}