package com.studymate.controller;

import com.studymate.dao.*;
import com.studymate.model.*;
import com.studymate.service.PlanningService;
import java.sql.SQLException;
import java.util.List;

public class StudyMateController {
    private final SubjectDAO subjects=new SubjectDAO();
    private final AssignmentDAO assignments=new AssignmentDAO();
    private final AvailabilityDAO availability=new AvailabilityDAO();
    private final StudySessionDAO sessions=new StudySessionDAO();
    private final PlanningService planner=new PlanningService(assignments,availability,sessions);

    public List<Subject> getSubjects() throws SQLException{return subjects.findAll();}
    public void saveSubject(Subject s)throws SQLException{subjects.save(s);}
    public void deleteSubject(int id)throws SQLException{subjects.delete(id);}
    public List<Assignment> getAssignments()throws SQLException{return assignments.findAll();}
    public void saveAssignment(Assignment a)throws SQLException{assignments.save(a);}
    public void deleteAssignment(int id)throws SQLException{assignments.delete(id);}
    public void completeAssignment(int id,boolean done)throws SQLException{assignments.setCompleted(id,done);}
    public List<Availability> getAvailability()throws SQLException{return availability.findAll();}
    public void addAvailability(Availability a)throws SQLException{availability.save(a);}
    public void deleteAvailability(int id)throws SQLException{availability.delete(id);}
    public List<StudySession> getSessions()throws SQLException{return sessions.findAll();}
    public void deleteSession(int id)throws SQLException{sessions.delete(id);}
    public int generatePlan()throws SQLException{return planner.generateSuggestions();}
    public int subjectCount()throws SQLException{return subjects.count();}
    public int assignmentCount()throws SQLException{return assignments.count();}
    public int completedCount()throws SQLException{return assignments.countCompleted();}
}
