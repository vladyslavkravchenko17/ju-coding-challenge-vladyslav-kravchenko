package models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Timesheet {
    private final Long timesheetId;
    private final Long workerId;
    private final Long agencyId;
    private final LocalDateTime createdDate;

    public Timesheet(Long timesheetId, Long workerId, Long agencyId, LocalDateTime createdDate) {
        this.timesheetId = timesheetId;
        this.workerId = workerId;
        this.agencyId = agencyId;
        this.createdDate = createdDate;
    }

    public Long getTimesheetId() {
        return timesheetId;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Timesheet timesheet = (Timesheet) o;
        return Objects.equals(timesheetId, timesheet.timesheetId) && Objects.equals(workerId, timesheet.workerId) && Objects.equals(agencyId, timesheet.agencyId) && Objects.equals(createdDate, timesheet.createdDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timesheetId, workerId, agencyId, createdDate);
    }

    @Override
    public String toString() {
        return "Timesheet{" +
                "timesheetId=" + timesheetId +
                ", workerId=" + workerId +
                ", agencyId=" + agencyId +
                ", createdDate=" + createdDate +
                '}';
    }
}
