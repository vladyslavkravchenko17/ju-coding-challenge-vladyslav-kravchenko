package services.timesheet.selection.impl;

import models.Timesheet;
import services.timesheet.selection.TimesheetSelectionService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.stream.Collectors;

public class DefaultTimesheetSelectionService implements TimesheetSelectionService {

    // Hardcoded for the exercise; in a real project, would use application.properties
    private static final int BATCH_SIZE = 150;

    /**
     * Selects a batch of timesheets from the given list, ensuring fair distribution across agencies.
     *
     * @param allTimesheets list of all available timesheets
     * @return list of selected timesheets forming the batch
     */
    @Override
    public List<Timesheet> selectTimesheets(List<Timesheet> allTimesheets) {
        if (allTimesheets == null || allTimesheets.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Queue<Timesheet>> groupedByAgency = groupAndSortTimesheetsByAgency(allTimesheets);
        List<Timesheet> selectedTimesheets = distributeTimesheets(groupedByAgency);

        return selectedTimesheets;
    }

    /**
     * Groups timesheets by agency ID and sorts each group by creation date.
     *
     * @param allTimesheets list of all timesheets
     * @return map of agency ID to queue of timesheets sorted by creation date
     */
    private Map<Long, Queue<Timesheet>> groupAndSortTimesheetsByAgency(List<Timesheet> allTimesheets) {
        return allTimesheets.stream()
                .collect(Collectors.groupingBy(
                        Timesheet::getAgencyId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                this::sortByCreatedDateAndToQueue
                        )
                ));
    }

    /**
     * Sorts the given list of timesheets by creation date and converts it into a queue.
     *
     * @param timesheets list of timesheets to sort
     * @return queue of timesheets sorted by creation date
     */
    private Queue<Timesheet> sortByCreatedDateAndToQueue(List<Timesheet> timesheets) {
        timesheets.sort(Comparator.comparing(Timesheet::getCreatedDate));
        return new LinkedList<>(timesheets);
    }

    /**
     * Selects timesheets from multiple agency queues in a round-robin manner.
     *
     * @param groupedByAgency map of agency ID to queue of timesheets
     * @return list of selected timesheets forming the batch
     */
    private List<Timesheet> distributeTimesheets(Map<Long, Queue<Timesheet>> groupedByAgency) {
        List<Timesheet> selectedTimesheets = new ArrayList<>();

        while (!groupedByAgency.isEmpty() && selectedTimesheets.size() < BATCH_SIZE) {
            Iterator<Map.Entry<Long, Queue<Timesheet>>> iterator = groupedByAgency.entrySet().iterator();

            while (iterator.hasNext() && selectedTimesheets.size() < BATCH_SIZE) {
                Map.Entry<Long, Queue<Timesheet>> entry = iterator.next();
                Queue<Timesheet> currentQueue = entry.getValue();

                Timesheet currentTimesheet = currentQueue.poll();
                if (currentTimesheet != null) selectedTimesheets.add(currentTimesheet);

                if (currentQueue.isEmpty()) iterator.remove();
            }

        }
        return selectedTimesheets;
    }

}