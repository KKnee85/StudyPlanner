# Original Vs Final Implementation
missing requirements implemented as original described

## FR1 User Registration
### Original
Users shall be able to create accounts linked to email or phone number, username, and password.
### Final Implementation
Reduced to just a standard username and password, no email or phone number verification.

## FR2 User Authentication
### Original
Users shall be able to log in/out, login shall accept username/email or phone number and password.
### Final Implementation
Username and password verification but not type cast.

## FR4 Scheduling
### Original
Users shall be able to schedule study blocks, due dates, and test times with options to associate each to 0 or more classes. Scheduled blocks must have configurable titles, time slots, and notification settings. Scheduling conflicts must be automatically recognized producing a prompt to update or ignore.
### Final Implementation
Due dates and test time condensed to tasks, no notification settings.

## FR5 Calendar View
### Original
Users shall be able to view all scheduled events in an automatically updated calendar format. Each scheduled block will be interact-able to update time tables and leave notes. 
### Final Implementation
Users can view all scheduled events in an automatically updated calendar format. Interactions moved to break out tabs on a left side bar for each feature. 

## FR6 Notifications
### Original
The system will automatically notify users of upcoming due dates and test times. Users shall be able to schedule and configure automatic notification reminders leading up to and during scheduled blocks.
### Final Implementation
Automated notifications ended up beyond the scope of this project. Upcoming due dates and test times can be sorted in the form of tasks on the task view along with completion marking and overdue sorting.
