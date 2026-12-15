# Test Results

## [US-01 Create Account](UserStories/UserStories.md#us-01-create-account)

| Test ID  | Action                                  | Steps                                                                                                                                                                                            | Expected Result                                                                                                                      | Status |
| -------- | --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------ | ------ |
| TC-01-01 | Create account and Login.               | Run Study Planner. Press "Create Account" button. Enter account name AlexStudent7 and a test password. Press "Create Account" Submit.                                                            | All three inputs accept values and the account is created.                                                                           | Passed |
| TC-01-02 | Create account using existing username. | Run Study Planner. Press "Create Account" button. Enter account name AlexStudent7 and a test password. Press "Create Account".                                                                   | Observe "That username is already taken." dialog.                                                                                    | Passed |
| TC-01-03 | Inspect protected password storage.     | Navigate to the JSON file location and open .studyplanner_accounts.json to view the stored password. Compare it with the entered password and the project’s agreed credential-protection method. | Stored credentials use the agreed protection method. Record implementation evidence and any difference from the criterion’s wording. | Passed |
| TC-01-04 | Verify account persistence.             | Close and reopen the application. Log in using the newly created account.                                                                                                                        | The saved account is available and login succeeds.                                                                                   | Passed |

## [US-02 Login/Logout](UserStories/UserStories.md#us-02-login//logout)

| Test ID  | Action                            | Steps                                                                                                    | Expected Result                                                                            | Status |
| -------- | --------------------------------- | -------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | ------ |
| TC-02-01 | Valid login and logout.           | Log in with the test account. Verify account access, then log out and try to reopen account information. | Valid credentials grant access. Logout ends the session and account access requires login. | Passed |
| TC-02-02 | Retain information after log out. | Create a task and change an available preference. Log out and back in.                                   | The deadline and changed preference retain their saved values.                             | Passed |
| TC-02-03 | Unique Changes Between Accounts   | Log in to the default account, username: Admin, password: admin.                                         | Verify task from AlexStudent7 account is not loaded                                        | Passed |
| TC-02-04 | Reject invalid credentials.       | Attempt login with an unknown username. Then use an existing username with an incorrect password.        | Both attempts deny account access. "Incorrect username or password." prompt is observed.   | Passed |

## [US-03 Create Classes](UserStories/UserStories.md#us-03-create-classes)

| Test ID  | Action                             | Steps                                                                                                                   | Expected Result                                                                                                             | Status |
| -------- | ---------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------ |
| TC-03-01 | Create a scheduled class.          | Create Software Engineering, ID SWE2050, meeting Monday 10:00–11:15 on an applicable date. Save and reopen its details. | Name, ID, meeting day/date and times match the entered values.                                                              | Passed |
| TC-03-02 | Save multiple classes.             | Create Database Systems, ID DB3200, with Monday 14:00–15:00 and Wednesday 09:00–10:30. Reopen its details.              | Both meeting entries retain their distinct days and times.                                                                  | Passed |
| TC-03-03 | Display saved classes in calendar. | Select dates matching both classes, then an unrelated weekday. Restart the app and recheck the matching dates.          | Each applicable day shows the correct class and time. Unrelated days do not show that class. Saved classes survive restart. | Passed |

## [US-04 Update Classes](UserStories/UserStories.md#us-04-update-classes)

| Test ID  | Action                        | Steps                                                                                                                          | Expected Result                                                                                                                                                           | Status |
| -------- | ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ |
| TC-04-02 | Cancel class deletion.        | Open "Classes" view, select a class, press "Delete Class" in the bottom right, observe class deletion prompt, select "Cancel". | The class and its calendar meetings remain available.                                                                                                                     | Passed |
| TC-04-01 | Confirm class deletion.       | Open "Classes" view, select a class, press "Delete Class" in the bottom right, observe class deletion prompt, select "Delete"  | A confirmation appears before deletion. Confirmation removes the class and its calendar meetings, tasks, and blocks, the class is no longer associated with any resource. | Passed |
| TC-04-03 | Change meeting date and time. | Change a class meeting from Monday 10:00–11:15 to Tuesday 13:00–14:15. Save and inspect both days.                             | The updated meeting appears on Tuesday. The previous Monday meeting is removed.                                                                                           | Passed |

## [US-05 Schedule Time Blocks](UserStories/UserStories.md#us-05-schedule-time-blocks)

| Test ID  | Action                   | Steps                                                                                                  | Expected Result                                                                          | Status |
| -------- | ------------------------ | ------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------- | ------ |
| TC-05-01 | Create a one-time block. | Create block session on the 15th, 14:00–15:30, with repeat set to Once. Inspect the 15th and the 22nd. | The 15th shows the title and time. The one-time block does not recur the following week. | Passed |
| TC-05-02 | Link a class.            | Create a block and select a class. Select the date schedule                                            | The right bar displays the bloke with the class code tagged on the right side.           | Passed |
| TC-05-03 | Repeat weekly.           | Create a Study Block with repeats set to weekly. Inspect the chosen date and the following weeks.      | The block appears on each weekly occurrence and is absent on the unrelated day.          | Failed |
| TC-05-04 | Repeat bi-weekly.        | Create a Study Block with repeats set to bi-weekly. Inspect the chosen date and the following weeks.   | Occurrences appear at two-week intervals.                                                | Failed |

## [US-06 Schedule Due Dates](UserStories/UserStories.md#us-06-schedule-due-dates)

| Test ID  | Action                         | Steps                                                                | Expected Result                                                                   | Status |
| -------- | ------------------------------ | -------------------------------------------------------------------- | --------------------------------------------------------------------------------- | ------ |
| TC-06-01 | Create a task.                 | Create a task from the calendar or tasks view. Select calendar date. | Date on calendar view has visible task indicator and the saved deadline displays. | Passed |
| TC-06-02 | Assign a class.                | Create another deadline assigned to a class. Select calendar date.   | The selected class association is displayed correctly.                            | Passed |
| TC-06-03 | Retain the task after restart. | Restart the app after task creation.                                 | Created task is still visible in both calendar date and tasks view.               | Passed |

## [US-07 Receive Conflict Notification](UserStories/UserStories.md#us-07-receive-conflict-notification)

| Test ID  | Action                               | Steps                                                                                                    | Expected Result                                                                            | Status          |
| -------- | ------------------------------------ | -------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | --------------- |
| TC-07-01 | Detect overlap and offer adjustment. | Save Block A on D, 10:00–11:00. Attempt Block B on D, 10:30–11:30.                                       | The system notifies the student of the overlap and prompts whether to adjust the schedule. | Passed          |
| TC-07-02 | Detect full containment.             | With Block A present, attempt a block from 10:15–10:45 on D, then a block from 09:30–11:30.              | Both overlapping ranges trigger a conflict notification.                                   | Passed          |
| TC-07-03 | Verify an automated suggestion.      | Trigger a conflict. Inspect the proposed replacement date/time against all existing blocks on that date. | A suggestion is generated and its entire time range is free of existing blocks.            | Blocked         |
| TC-07-04 | Check separate times and dates.      | Attempt a non-overlapping block on D from 13:00–14:00 and another block on D + 1 from 10:00–11:00.       | Neither attempt triggers an overlap notification for Block A.                              | Passed          |

## [US-08 View My Calendar](UserStories/UserStories.md#us-08-view-my-calendar)

| Test ID   | Action                  | Steps                                                                                                | Expected Result                                                                                   | Status |
| --------- | ----------------------- | ---------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------ |
| TC-08-011 | Calendar View on Login. | Log out, then log in successfully. Observe the first screen.                                         | The first screen displays a recognizable calendar layout.                                         | Passed |
| TC-08-02  | Show scheduled blocks.  | Save two blocks with equal dates, titles, and time ranges. View the calendar and select chosen date. | Both blocks are represented and their titles and time periods are available in the calendar view. | Passed |
| TC-08-03  | Navigate between dates. | View a populated date, an empty date and a date in another month. Return to the populated date.      | Each date shows its own commitments. Navigation preserves the correct titles and times.           | Passed |

## [US-09 View Block Details](UserStories/UserStories.md#us-09-view-block-details)

| Test ID  | Action                                 | Steps                                                                                                                 | Expected Result                                                                                 | Status  |
| -------- | -------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | ------- |
| TC-09-01 | Open the correct block details.        | Create Block A and Block B with different notes. Select A, close its details, then select B.                          | Each block opens its own submenu/details with the correct content.                              | Blocked |
| TC-09-02 | Display linked information.            | Prepare a block linked to SWE2050, with notes, a class resource, an upcoming test and a deadline. Open block details. | Linked class, resource, notes, upcoming test and deadline information are displayed accurately. | Blocked |
| TC-09-03 | Show information for multiple classes. | Link a second class with its own resource and deadline to the same block. Reopen the details.                         | Details include the relevant information for both linked classes.                               | Blocked |

## [US-10 Update Block Details](UserStories/UserStories.md#us-10-update-block-details)

| Test ID  | Action                 | Steps                                                                                             | Expected Result                                                                | Status  |
| -------- | ---------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ | ------- |
| TC-10-01 | Edit notes.            | Open a block’s submenu, choose its update option, change notes and save. Reopen it.               | Update controls are available and the changed notes are retained.              | Blocked |
| TC-10-02 | Move a block.          | Edit a block from the block view. Updates its date, time, or both.                                | The block appears at its new date/time and its previous occurrence is removed. | Passed  |
| TC-10-03 | Change linked classes. | Edit a block from block view. Change its associated class or associate a class to the block.      | Calendar and Study blocks view display changed or newly associated class       | Passed  |
| TC-10-04 | Delete a block.        | Delete a one-time block using the "Study blocks" view, then revisit its date and restart the app. | The block is removed from the calendar and saved data.                         | Passed  |

## [US-11 Receive Due Date Notifications](UserStories/UserStories.md#us-11-receive-due-date-notifications)

| Test ID  | Action                                | Steps                                                                                                                                                                                                         | Expected Result                                                                                             | Status     |
| -------- | ------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- | ---------- |
| TC-11-01 | Enable notifications and defaults.    | In a fresh notification setup, open the reminder feature. Accept the enable prompt. Create a deadline.                                                                                                        | The enable prompt appears and the new deadline receives default reminder settings.                          | Untestable |
| TC-11-02 | Toggle global and item notifications. | Create two near-future deadlines. Disable notifications globally and observe their reminder times. Re-enable globally, disable only one item, and repeat with new test times. Global disable suppresses both. | With global enable, the disabled item stays silent while the enabled item notifies.                         | Untestable |
| TC-11-03 | Set reminder intervals.               | For a deadline, configure 1-week, 1-day and 1-hour reminders where supported. Use an approved test clock or scheduler to reach each trigger.                                                                  | Each saved interval generates a reminder at the corresponding time before the deadline.                     | Untestable |
| TC-11-04 | Reschedule and cancel reminders.      | Move a deadline to a new date/time and inspect scheduled triggers. Delete another deadline before its reminder. Reach the old and new trigger times.                                                          | Updated reminders follow the new due time. Old triggers and reminders for the deleted deadline do not fire. | Untestable |
| TC-11-05 | Notify at the due time.               | Enable notifications for a near-future deadline and wait until its due time using the approved test clock.                                                                                                    | A notification is delivered at the due time, as requested in the story goal.                                | Untestable |

## [US-12 Save a Resource](UserStories/UserStories.md#us-12-save-a-resource)

| Test ID  | Action                     | Steps                                                                                                                       | Expected Result                                                           | Status |
| -------- | -------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- | ------ |
| TC-12-01 | Save a resource URL.       | Open the resources menu. Click Add Resource and save a URL. Save https://kotlinlang.org/docs/home.html as Kotlin reference. | The named link is saved and listed in the dedicated resources menu.       | Passed |
| TC-12-02 | Save a named file.         | Open the resources menu. Click Add Resource and link a small sample PDF as Course notes.                                    | The named file is saved and listed in the resources menu.                 | Passed |
| TC-12-03 | Open and retain resources. | Open the link and file from the resources menu. Restart the app and open them again.                                        | The intended web page and PDF open successfully before and after restart. | Passed |

## [US-13 Associate resources with classes](UserStories/UserStories.md#us-13-associate-resources-with-classes)

| Test ID  | Action                         | Steps                                                                                               | Expected Result                                                                 | Status  |
| -------- | ------------------------------ | --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------- | ------- |
| TC-13-01 | Save zero and one association. | Save the URL resource with no class and the file resource B with SWE2050. Restart and inspect both. | URL resource remains unassigned. File resource retains its SWE2050 association. | Passed  |
| TC-13-02 | Save multiple associations.    | Associate the file resource with SWE2050 and DB3200. Save, restart and inspect it.                  | Both associations remain saved.                                                 | Passed  |
| TC-13-03 | Sort or group by class.        | Select the class-based sorting/grouping option. Inspect both class groups and unassigned resources. | Resources are organized by their associations.                                  | Blocked |

## [US-14 Access resources from calendar block](UserStories/UserStories.md#us-14-access-resources-from-calendar-block)

| Test ID  | Action                                 | Steps                                                                                             | Expected Result                                                                                         | Status  |
| -------- | -------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- | ------- |
| TC-14-01 | Open a class resource from a block.    | Link SWE2050 to a block and save a resource for SWE2050. Select the block and open that resource. | The associated resource is accessible and opens correctly.                                              | Blocked |
| TC-14-02 | Show resources for every linked class. | Link SWE2050 and DB3200, each with a distinct resource, to a block. Open its details.             | Resources from both linked classes are displayed.                                                       | Blocked |
| TC-14-03 | Handle a block without classes.        | Create a block with no linked classes. Select it after viewing a block with resources.            | The unlinked block displays no class resources, including resources from the previously selected block. | Blocked |

## [US-15 Update resource list](UserStories/UserStories.md#us-15-update-resource-list)

| Test ID  | Action                        | Steps                                                                                                          | Expected Result                                                                                                         | Status |
| -------- | ----------------------------- | -------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | ------ |
| TC-15-01 | Edit resource title and URL.  | Change a saved link’s title and destination to another valid page. Save and open it from the resources menu.   | Resource menu displays the updated title and opens the updated destination.                                             | Passed |
| TC-15-02 | Replace a saved file.         | Replace a saved PDF with a different sample PDF. Save and open it from the resources menu.                     | Resource menu opens the replacement file.                                                                               | Passed |
| TC-15-03 | Change class associations.    | Move a resource from SWE2050 to DB3200. Inspect resources in the Classes detailed view. Restart and repeat.    | SWE2050 no longer has it in the resource list. DB3200 has it in the resource list, and the association change persists. | Passed |
| TC-15-04 | Delete a resource everywhere. | Delete a resource linked to both classes. Check the resource menu and class associations. Restart and recheck. | All references and resource access points are removed and remain removed after restart.                                 | Passed |
