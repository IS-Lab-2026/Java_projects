package com.studymate.service;

import com.studymate.dao.*;
import com.studymate.model.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;

public class PlanningService {
    private final AssignmentDAO assignmentDAO;
    private final AvailabilityDAO availabilityDAO;
    private final StudySessionDAO sessionDAO;

    public PlanningService(AssignmentDAO a, AvailabilityDAO v, StudySessionDAO s) {
        assignmentDAO=a; availabilityDAO=v; sessionDAO=s;
    }

    // Rule-based scheduler: sorts unfinished assignments by due date, then priority,
    // and places study blocks into explicitly recorded AVAILABLE time periods.
    public int generateSuggestions() throws SQLException {
        List<Assignment> tasks=new ArrayList<>(assignmentDAO.findAll());
        tasks.removeIf(Assignment::isCompleted);
        tasks.sort(Comparator.comparing(Assignment::getDueDate)
            .thenComparingInt(a -> priorityRank(a.getPriority())));
        List<Availability> slots=availabilityDAO.findAll();
        slots.removeIf(v -> !"AVAILABLE".equalsIgnoreCase(v.getKind()));
        sessionDAO.clearGenerated();
        int created=0;
        for(Assignment task:tasks){
            double remaining=task.getEstimatedHours();
            for(Availability slot:slots){
                if(remaining<=0) break;
                LocalDate date=LocalDate.parse(slot.getDate());
                if(date.isBefore(LocalDate.now())) continue;
                LocalTime start=LocalTime.parse(slot.getStartTime());
                LocalTime end=LocalTime.parse(slot.getEndTime());
                long availableMinutes=Duration.between(start,end).toMinutes();
                if(availableMinutes<30) continue;
                int minutes=(int)Math.min(Math.min(availableMinutes, remaining*60),120);
                if(minutes<30) continue;
                LocalTime finish=start.plusMinutes(minutes);
                sessionDAO.add(new StudySession(0,task.getId(),task.getTitle(),slot.getDate(),
                        start.toString(),finish.toString(),false));
                created++;
                remaining-=minutes/60.0;
                // One session per availability slot; do not reuse the same slot for another task.
                slots.remove(slot);
                break;
            }
        }
        return created;
    }
    private int priorityRank(String p) {
        if("HIGH".equalsIgnoreCase(p)) return 0;
        if("LOW".equalsIgnoreCase(p)) return 2;
        return 1;
    }
}
