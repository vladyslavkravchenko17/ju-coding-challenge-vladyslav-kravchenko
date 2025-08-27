package services;

import models.Timesheet;
import org.junit.jupiter.api.Test;
import services.timesheet.selection.TimesheetSelectionService;
import services.timesheet.selection.impl.DefaultTimesheetSelectionService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimesheetSelectionServiceTest {

    // Hardcoded for the exercise; in a real project, would use application.properties
    private static final int BATCH_SIZE = 150;
    private final TimesheetSelectionService service = new DefaultTimesheetSelectionService();

    /**
     * Ensures fair selection when one agency has a large batch "noisy neighbour",
     * so that other agencies are still represented in the selected batch.
     */
    @Test
    void selectsFairlyWhenNoisyNeighbourExists() {
        List<Timesheet> allTimesheets = new ArrayList<>();

        allTimesheets.addAll(
                createTimesheets(1, 1, 1, LocalDateTime.now(), 10000)
        );

        allTimesheets.addAll(
                createTimesheets(1, 1, 2, LocalDateTime.now(), 1)
        );

        List<Timesheet> selected = service.selectTimesheets(allTimesheets);

        long countAgencyId1 = selected.stream().filter(timesheet -> timesheet.getAgencyId() == 1L).count();
        long countAgencyId2 = selected.stream().filter(timesheet -> timesheet.getAgencyId() == 2L).count();

        assertEquals(BATCH_SIZE - 1, countAgencyId1,
                "Agency with ID 1 should have" + (BATCH_SIZE - 1) + " timesheets selected");
        assertEquals(1, countAgencyId2, "Agency with ID 2 should have 1 timesheet selected");
    }

    // Test follows the scenario from the exercise description.
    // Assumes BATCH_SIZE = 150; may not work correctly if BATCH_SIZE changes.
    /**
     * Checks that timesheets are distributed equally across 30 agencies
     * when each agency has 5 or more timesheets available.
     */
    @Test
    void distributesEquallyAcrossThirtyAgencies() {
        List<Timesheet> allTimesheets = new ArrayList<>();

        for (long agencyId = 1; agencyId <= 30; agencyId++) {
            allTimesheets.addAll(
                    createTimesheets(1, 1, agencyId, LocalDateTime.now(), 5)
            );
        }

        List<Timesheet> selected = service.selectTimesheets(allTimesheets);

        Map<Long, Long> countPerAgency = selected.stream()
                .collect(Collectors.groupingBy(Timesheet::getAgencyId, Collectors.counting()));

        long expectedCount = countPerAgency.values().stream().findFirst().orElse(0L);

        assertTrue(countPerAgency.values().stream().allMatch(count -> count == expectedCount),
                "All agencies should have the same number of selected timesheets");
    }

    /**
     * Verifies that the selected batch contains exactly BATCH_SIZE timesheets
     * when enough timesheets are available.
     */
    @Test
    void fillsBatchExactlyToSize() {
        List<Timesheet> allTimesheets = new ArrayList<>();

        for (long agencyId = 1; agencyId <= 11; agencyId++) {
            allTimesheets.addAll(
                    createTimesheets(1, 1, agencyId, LocalDateTime.now(), 20)
            );
        }

        List<Timesheet> selected = service.selectTimesheets(allTimesheets);
        assertEquals(BATCH_SIZE, selected.size(), "The selected batch should contain exactly 150 timesheets");
    }

    /**
     * Ensures that an empty list is returned when no timesheets are available.
     */
    @Test
    void returnsEmptyListWhenNoTimesheets() {
        List<Timesheet> selected = service.selectTimesheets(Collections.emptyList());
        assertTrue(selected.isEmpty(), "Should return empty list when no timesheets are available");
    }

    /**
     * Ensures that all available timesheets are returned if their total count
     * is less than the batch size.
     */
    @Test
    void returnsAllWhenFewerThanBatchSize() {
        List<Timesheet> allTimesheets = new ArrayList<>();

        for (long agencyId = 1; agencyId <= 5; agencyId++) {
            allTimesheets.addAll(
                    createTimesheets(1, 1, agencyId, LocalDateTime.now(), 5)
            );
        }
        List<Timesheet> selected = service.selectTimesheets(allTimesheets);
        assertEquals(allTimesheets.size(), selected.size(),
                "Should return all timesheets if total is less than batch size");
    }

    /**
     * Creates a list of Timesheet objects for a given agency.
     *
     * @param timesheetId    starting ID for the first timesheet
     * @param workerId       starting worker ID for the first timesheet
     * @param agencyId       ID of the agency that owns the timesheets
     * @param dateTime       creation timestamp assigned to all timesheets
     * @param timesheetCount number of timesheets to generate
     * @return list of generated timesheets
     */
    private List<Timesheet> createTimesheets(long timesheetId, long workerId, long agencyId, LocalDateTime dateTime, int timesheetCount) {
        List<Timesheet> timesheets = new ArrayList<>();

        for (int i = 0; i < timesheetCount; i++) {
            timesheets.add(new Timesheet(timesheetId++, workerId++, agencyId, dateTime));
        }

        return timesheets;
    }
}
