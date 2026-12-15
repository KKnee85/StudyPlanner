# Test Results

## [US-01 Create Account](UserStories/UserStories.md#us-01-create-account)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-01-01 | Create account and Login. | Run Study Planner. Press "Create Account" button. Enter account name AlexStudent7 and a test password. Press "Create Account" Submit. | All three inputs accept values and the account is created. | Passed |
| TC-01-02 | Create account using existing username. | Run Study Planner. Press "Create Account" button. Enter account name AlexStudent7 and a test password. Press "Create Account". | Observe "That username is already taken." dialog. | Passed |
| TC-01-03 | Inspect protected password storage. | Navigate to the JSON file location and open .studyplanner_accounts.json to view the stored password. Compare it with the entered password and the project’s agreed credential-protection method. | Stored credentials use the agreed protection method. Record implementation evidence and any difference from the criterion’s wording. | Passed |
| TC-01-04 | Verify account persistence. | Close and reopen the application. Log in using the newly created account. | The saved account is available and login succeeds. | Passed |

## [US-02 Login/Logout](UserStories/UserStories.md#us-02-login//logout)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-02-01 | Valid login and logout. | Log in with the test account. Verify account access, then log out and try to reopen account information. | Valid credentials grant access. Logout ends the session and account access requires login. | Passed |
| TC-02-02 | Retain information after log out. | Create a task and change an available preference. Log out and back in. | The deadline and changed preference retain their saved values. | Passed |
| TC-02-03 | Unique Changes Between Accounts | Log in to the default account, username: Admin, password: admin. | Verify task from AlexStudent7 account is not loaded | Passed |
| TC-02-04 | Reject invalid credentials. | Attempt login with an unknown username. Then use an existing username with an incorrect password. | Both attempts deny account access. "Incorrect username or password." prompt is observed. | Passed |

## [US-03 Create Classes](UserStories/UserStories.md#us-03-create-classes)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-03-01 | Create a scheduled class. | Create Software Engineering, ID SWE2050, meeting Monday 10:00–11:15 on an applicable date. Save and reopen its details. | Name, ID, meeting day/date and times match the entered values. | Passed |
| TC-03-02 | Save multiple classes. | Create Database Systems, ID DB3200, with Monday 14:00–15:00 and Wednesday 09:00–10:30. Reopen its details. | Both meeting entries retain their distinct days and times. | Passed |
| TC-03-03 | Display saved classes in calendar.| Select dates matching both classes, then an unrelated weekday. Restart the app and recheck the matching dates. | Each applicable day shows the correct class and time. Unrelated days do not show that class. Saved classes survive restart. | Passed |

## [US-04 Update Classes](UserStories/UserStories.md#us-04-update-classes)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-04-02 | Cancel class deletion. | Open "Classes" view, select a class, press "Delete Class" in the bottom right, observe class deletion prompt, select "Cancel". | The class and its calendar meetings remain available. | Passed |
| TC-04-01 | Confirm class deletion. | Open "Classes" view, select a class, press "Delete Class" in the bottom right, observe class deletion prompt, select "Delete" | A confirmation appears before deletion. Confirmation removes the class and its calendar meetings, tasks, and blocks, the class is no longer associated with any resource. | Passed |
| TC-04-03 | Change meeting date and time. Change a class meeting from Monday 10:00–11:15 to Tuesday 13:00–14:15. Save and inspect both days. | The updated meeting appears on Tuesday. The previous Monday meeting is removed. | Passed |

## [US-05 Schedule Time Blocks](UserStories/UserStories.md#us-05-schedule-time-blocks)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-05-01 | Create a one-time block. Create Study session on test date D, 14:00–15:30, with repeat set to Once. Inspect D and D + 7 days. | D shows the title and time. The one-time block does not recur the following week. | Not run |
| TC-05-02 | Link multiple classes. Create a block and link both SWE2050 and DB3200. Save and reopen its details. | Both class associations are retained and displayed. | Not run |
| TC-05-03 | Repeat weekly. Create Weekly review on D, 16:00–17:00, repeating weekly. Inspect D, D + 7, D + 14 and D + 1. | The block appears on each weekly occurrence and is absent on the unrelated day. | Not run |
| TC-05-04 | Repeat bi-weekly. Create Fortnightly review on D, repeating bi-weekly. Inspect D, D + 7, D + 14 and D + 28. | Occurrences appear at two-week intervals. D + 7 has no occurrence of this block. | Not run |

## [US-06 Schedule Due Dates](UserStories/UserStories.md#us-06-schedule-due-dates)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-06-01 | Create a deadline. Create Lab report due on D at 17:00. Save, select D and reopen the deadline details. | D has a visible deadline indicator and the saved deadline displays 17:00. | Not run |
| TC-06-02 | Assign a class. Create another deadline assigned to SWE2050. Reopen its details. | The selected class association is displayed correctly. | Not run |
| TC-06-03 | Retain the deadline after restart. Restart the app and select D. Inspect both deadlines and their details. | Saved dates, times and class associations are retained, and the calendar indicators remain visible. | Not run |

## [US-07 Receive Conflict Notification](UserStories/UserStories.md#us-07-receive-conflict-notification)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-07-01 | Detect overlap and offer adjustment. Save Block A on D, 10:00–11:00. Attempt Block B on D, 10:30–11:30. | The system notifies the student of the overlap and prompts whether to adjust the schedule. | Not run |
| TC-07-02 | Detect full containment. With Block A present, attempt a block from 10:15–10:45 on D, then a block from 09:30–11:30. | Both overlapping ranges trigger a conflict notification. | Not run |
| TC-07-03 | Verify an automated suggestion. Trigger a conflict. Inspect the proposed replacement date/time against all existing blocks on that date. | A suggestion is generated and its entire time range is free of existing blocks. | Not run |
| TC-07-04 | Check separate times and dates. Attempt a non-overlapping block on D from 13:00–14:00 and another block on D + 1 from 10:00–11:00. | Neither attempt triggers an overlap notification for Block A. | Not run |

## [US-08 View My Calendar](UserStories/UserStories.md#us-08-view-my-calendar)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-08-011 | Open calendar after login. Log out, then log in successfully. Observe the first screen. | The first screen displays a recognizable calendar layout. | Not run |
| TC-08-02 | Show scheduled blocks. Save two blocks on D with different titles and time ranges. View the calendar and select D. | Both blocks are represented and their titles and time periods are available in the calendar view. | Not run |
| TC-08-03 | Navigate between dates. View a populated date, an empty date and a date in another month. Return to the populated date. | Each date shows its own commitments. Navigation preserves the correct titles and times. | Not run |

## [US-09 View Block Details](UserStories/UserStories.md#us-09-view-block-details)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-09-01 | Open the correct block details. Create Block A and Block B with different notes. Select A, close its details, then select B. | Each block opens its own submenu/details with the correct content. | Not run |
| TC-09-02 | Display linked information. Prepare a block linked to SWE2050, with notes, a class resource, an upcoming test and a deadline. Open block details. | Linked class, resource, notes, upcoming test and deadline information are displayed accurately. | Not run |
| TC-09-03 | Show information for multiple classes. Link a second class with its own resource and deadline to the same block. Reopen the details. | Details include the relevant information for both linked classes. | Not run |

## [US-10 Update Block Details](UserStories/UserStories.md#us-10-update-block-details)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-10-01 | Edit notes. Open a block’s submenu, choose its update option, change notes and save. Reopen it. | Update controls are available and the changed notes are retained. | Not run |
| TC-10-02 | Move a block. Change a block from D 14:00–15:00 to D + 1, 16:00–17:30. Inspect both dates. | The block appears at its new date/time and its previous occurrence is removed. | Not run |
| TC-10-03 | Change linked classes. Link SWE2050 and DB3200 to a block. Save. Remove SWE2050, save and reopen. | DB3200 remains linked and SWE2050 is removed. Class-related details reflect the change. | Not run |
| TC-10-04 | Delete a block. Delete a one-time block using its submenu, then revisit its date and restart the app. | The block is removed from the calendar and saved data. | Not run |

## [US-11 Receive Due Date Notifications](UserStories/UserStories.md#us-11-receive-due-date-notifications)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-11-01 | Enable notifications and defaults. In a fresh notification setup, open the reminder feature. Accept the enable prompt. Create a deadline. | The enable prompt appears and the new deadline receives default reminder settings. | Not run |
| TC-11-02 | Toggle global and item notifications. Create two near-future deadlines. Disable notifications globally and observe their reminder times. Re-enable globally, disable only one item, and repeat with new test times. | Global disable suppresses both. With global enable, the disabled item stays silent while the enabled item notifies. | Not run |
| TC-11-03 | Set reminder intervals. For a deadline, configure 1-week, 1-day and 1-hour reminders where supported. Use an approved test clock or scheduler to reach each trigger. | Each saved interval generates a reminder at the corresponding time before the deadline. | Not run |
| TC-11-04 | Reschedule and cancel reminders. Move a deadline to a new date/time and inspect scheduled triggers. Delete another deadline before its reminder. Reach the old and new trigger times. | Updated reminders follow the new due time. Old triggers and reminders for the deleted deadline do not fire. | Not run |
| TC-11-05 | Notify at the due time. Enable notifications for a near-future deadline and wait until its due time using the approved test clock. | A notification is delivered at the due time, as requested in the story goal. | Not run |

## [US-12 Save a Resource](UserStories/UserStories.md#us-12-save-a-resource)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-12-01 | Save a named link. Save https://kotlinlang.org/docs/home.html as Kotlin reference. Open the resources menu. | The named link is saved and listed in the dedicated resources menu. | Not run |
| TC-12-02 | Save a named file. Upload a small sample PDF as Course notes. Open the resources menu. | The named file is saved and listed in the resources menu. | Not run |
| TC-12-03 | Open and retain resources. Open the link and file from the resources menu. Restart the app and open them again. | The intended web page and PDF open successfully before and after restart. | Not run |

## [US-13 Associate resources with classes](UserStories/UserStories.md#us-13-associate-resources-with-classes)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-13-01 | Save zero and one association. Save Resource A with no class and Resource B with SWE2050. Restart and inspect both. | A remains unassigned. B retains its SWE2050 association. | Not run |
| TC-13-02 | Save multiple associations. Associate Resource C with SWE2050 and DB3200. Save, restart and inspect it. | Both associations remain saved. | Not run |
| TC-13-03 | Sort or group by class. Select the class-based sorting/grouping option with A, B and C present. Inspect both class groups and unassigned resources. | Resources are organized by their associations. If grouping repeats C under both classes, each entry opens the same saved resource. | Not run |

## [US-14 Access resources from calendar block](UserStories/UserStories.md#us-14-access-resources-from-calendar-block)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-14-01 | Open a class resource from a block. Link SWE2050 to a block and save a resource for SWE2050. Select the block and open that resource. | The associated resource is accessible and opens correctly. | Not run |
| TC-14-02 | Show resources for every linked class. Link SWE2050 and DB3200, each with a distinct resource, to a block. Open its details. | Resources from both linked classes are displayed. | Not run |
| TC-14-03 | Handle a block without classes. Create a block with no linked classes. Select it after viewing a block with resources. | The unlinked block displays no class resources, including resources from the previously selected block. | Not run |

## [US-15 Update resource list](UserStories/UserStories.md#us-15-update-resource-list)

| Test ID | Action |Steps | Expected Result | Status |
| --- | --- | --- | --- | --- |
| TC-15-01 | Edit resource title and link. Change a saved link’s title and destination to another valid page. Save and open it from the resources menu and a linked block. | Both access points display the updated title and open the updated destination. | Not run |
| TC-15-02 | Replace a saved file. Replace a saved PDF with a different sample PDF. Save and open it from the resources menu and a linked block. | Both access points open the replacement file. | Not run |
| TC-15-03 | Change class associations. Move a resource from SWE2050 to DB3200. Inspect resources from blocks linked separately to each class. Restart and repeat. | SWE2050 no longer exposes it. DB3200 exposes it, and the association change persists. | Not run |
| TC-15-04 | Delete a resource everywhere. Delete a resource linked to both classes. Check the resource list, class associations and both classes’ calendar blocks. Restart and recheck. | All references and resource access points are removed and remain removed after restart. | Not run |
