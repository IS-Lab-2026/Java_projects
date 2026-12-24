package com.mycompany.clubconnect;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class StudentLead implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String id;
    private final String clubId;
    private final String clubName;
    private String fullName;
    private String whatsappNumber;
    private String universityEmail;
    private String academicProgram;
    private final String submittedAt;
    private boolean onboarded;

    public StudentLead(String id,
                       String clubId,
                       String clubName,
                       String fullName,
                       String whatsappNumber,
                       String universityEmail,
                       String academicProgram) {
        this.id = Objects.requireNonNull(id, "Lead ID cannot be null").trim();
        this.clubId = Objects.requireNonNull(clubId, "Club ID cannot be null").trim();
        this.clubName = Objects.requireNonNull(clubName, "Club name cannot be null").trim();
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.whatsappNumber = Objects.requireNonNull(whatsappNumber, "WhatsApp number cannot be null").trim();
        this.universityEmail = Objects.requireNonNull(universityEmail, "University email cannot be null").trim();
        this.academicProgram = Objects.requireNonNull(academicProgram, "Academic program cannot be null").trim();
        this.submittedAt = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        this.onboarded = false;
    }

    public String getId() {
        return id;
    }

    public String getClubId() {
        return clubId;
    }

    public String getClubName() {
        return clubName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName.trim();
        }
    }

    public String getWhatsappNumber() {
        return whatsappNumber;
    }

    public void setWhatsappNumber(String whatsappNumber) {
        if (whatsappNumber != null && !whatsappNumber.trim().isEmpty()) {
            this.whatsappNumber = whatsappNumber.trim();
        }
    }

    public String getUniversityEmail() {
        return universityEmail;
    }

    public void setUniversityEmail(String universityEmail) {
        if (universityEmail != null && !universityEmail.trim().isEmpty()) {
            this.universityEmail = universityEmail.trim();
        }
    }

    public String getAcademicProgram() {
        return academicProgram;
    }

    public void setAcademicProgram(String academicProgram) {
        if (academicProgram != null && !academicProgram.trim().isEmpty()) {
            this.academicProgram = academicProgram.trim();
        }
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public boolean isOnboarded() {
        return onboarded;
    }

    public void setOnboarded(boolean onboarded) {
        this.onboarded = onboarded;
    }

    public void toggleOnboarded() {
        this.onboarded = !this.onboarded;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StudentLead)) {
            return false;
        }
        StudentLead other = (StudentLead) o;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    public StudentLead(String id,
                       String clubId,
                       String clubName,
                       String fullName,
                       String whatsappNumber,
                       String universityEmail,
                       String academicProgram,
                       String submittedAt,
                       boolean onboarded) {
        this.id = Objects.requireNonNull(id, "Lead ID cannot be null").trim();
        this.clubId = Objects.requireNonNull(clubId, "Club ID cannot be null").trim();
        this.clubName = Objects.requireNonNull(clubName, "Club name cannot be null").trim();
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.whatsappNumber = Objects.requireNonNull(whatsappNumber, "WhatsApp number cannot be null").trim();
        this.universityEmail = Objects.requireNonNull(universityEmail, "University email cannot be null").trim();
        this.academicProgram = Objects.requireNonNull(academicProgram, "Academic program cannot be null").trim();
        this.submittedAt = submittedAt == null || submittedAt.trim().isEmpty()
                ? LocalDateTime.now().format(TIMESTAMP_FORMAT)
                : submittedAt.trim();
        this.onboarded = onboarded;
    }
    
    
}