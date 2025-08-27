package services.timesheet.selection;

import models.Timesheet;

import java.util.List;

public interface TimesheetSelectionService {
    public List<Timesheet> selectTimesheets(List<Timesheet> allTimesheets);
}
