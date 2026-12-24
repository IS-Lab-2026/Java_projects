package campusfix;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

public record FaultTicket(
        String id,
        String reporter,
        String location,
        String category,
        String urgency,
        String description,
        Instant reportedAt,
        String technician,
        TicketStatus status,
        Instant resolvedAt,
        BigDecimal replacementCost) {

    FaultTicket withAssignment(String newTechnician, TicketStatus newStatus) {
        return new FaultTicket(id, reporter, location, category, urgency, description,
                reportedAt, newTechnician, newStatus, null, null);
    }

    FaultTicket resolved(Instant completedAt, BigDecimal cost) {
        return new FaultTicket(id, reporter, location, category, urgency, description,
                reportedAt, technician, TicketStatus.RESOLVED, completedAt, cost);
    }

    public Duration resolutionDuration() {
        return resolvedAt == null ? null : Duration.between(reportedAt, resolvedAt);
    }
}
