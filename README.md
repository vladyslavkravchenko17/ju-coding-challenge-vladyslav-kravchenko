# Fair timesheet distribution challenge

## Introduction
Thank you for taking the time to complete this challenge. It's suggested that you read through the entirety of the specification before starting the challenge to make sure you are clear on the assignment. If you have any doubts, don't hesitate to reach out: you don't lose points for asking questions.

There are only three rules:
- You may take as much time as you need to complete this test, but we estimate it should take around two hours.
- While we make every effort to ensure that the specification is clear, it is not intended to be entirely watertight. You are encouraged to ask questions if anything is unclear.
- You are required to write at least three test cases: one for each scenario described under *Example scenarios*. However, we encourage you to write as many as you'd like.

## Background
A timesheet in the world of JoinedUp is a collection of shifts, constrained to a specific worker and agency.

Timesheets involve complex rate calculations, including tricky overtime rules, adjustments, daily and weekly guarantees, local legislation, and more. We handle very high volumes, and these calculations are computationally expensive, so we opt to cache the results rather than compute them on the fly. This means that whenever a timesheet or its associated data changes, we must re-run the calculations to ensure the cached values remain up to date.

To manage this timesheet processing effectively, we use a queue paired with a background process which, for every execution, selects 150 timesheets and processes them asynchronously.

This exercise will be focusing on the *selection* of the timesheets per batch, rather than the complexities of the calculations themselves. The problem described in this specification is a real world issue solved by our Engineering teams.

## Problem statement
The processing of the queue currently follows a First-In-First-Out (FIFO) system, meaning in any given job execution, the timesheet selection logic simply takes the oldest 150 timesheets and processes them.

This leaves us susceptible to a "noisy neighbour" problem, as one agency could dominate the queue, causing large delays for other agencies.

For example, if Agency A makes a change on 10,000 timesheets in a bulk operation, and shortly after Agency B performs an operation on a single timesheet, the FIFO system means Agency B must wait until all 10,000 timesheets from Agency A are processed first. This delays Agency B's expected quick processing time for its single timesheet.

## Solution
The solution is to implement a "fair distribution" policy in the timesheet selection logic, ensuring that **all** agencies in the queue have at least one timesheet processed per execution. *It is safe to assume for the purpose of this challenge that the number of agencies will never surpass the timesheet batch size of 150*.

We would like to preserve the date ordering within each agency-partitioned group of timesheets.

### Example scenarios
In the example in the problem statement, the fair distribution algorithm should result in 149 timesheets being selected for Agency A, and 1 for Agency B.

In another scenario where 30 agencies have 5 or more timesheets awaiting processing, each agency should have an equal number of timesheets selected (`batch size / agency count` / `150 / 30`).

The batch size of 150 should always be filled. In other words, if all agencies already have an equal number of timesheets assigned, but there is remaining space within the batch, we should allocate extra timesheets cyclically until the batch size has been fulfilled.

## To get you going
We have included a blank Java project to get you started, with a skeleton `Timesheet` model and a `TimesheetSelectionService` containing a single method which returns `List<Timesheet>` (you may change this if you desire).

We have also included a blank `TimesheetSelectionServiceTest` for you to write your test cases. In `test/resources/timesheets.json`, there is some sample data that you are welcome to use as a stub in your tests. You are equally welcome to disregard it and set up your own data. Whatever works for you.

You may amend the base files as you see fit. You are welcome to adopt whatever data structures that you deem to make sense.

## Good luck!
Good luck - and remember to reach out if you have any questions.