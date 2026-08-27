# Beluga Vacation Manager
## In Practice
### Configuration
Create a **Vacation Configuration**.
- **Total Days** is the amount of vacation days in a year.
- **Carryover Time** is an amount of days after the start of a new year where the user can still use last year's vacation days.
Create a **Working Week**.
- Mark the days where the user is working. Any others will not be regarded when calculating vacation time.

In Business Partner > User (Contact), add your configs to your users.  
This will fill the *Remaining Vacation Days* field.
Replacing the config will update the field by the difference.
### Usage
Open the **Vacation Calendar**.  
Select a day and fill out the info.
The vacation request will be created.

Any requested vacations can be clicked to open it in the same popup.  
When the vacation is marked *Approved* and saved:
- It can no longer be modified.
- The employee's *Remaining Vacation Days* will be adjusted according to the vacation's duration and their *Working Week*.
### Common Issues
- When the server's timezone and iDempiere's timezone diverge, the calendar will show erratic behavior concerning the default values on dates.
