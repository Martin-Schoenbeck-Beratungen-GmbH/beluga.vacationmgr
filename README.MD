# Beluga Vacation Manager
## In Practice
### Configuration
Add the approval permission to a role.
- Go to `Role Data Access` > `Column Access`
- Add an entry for table `SBVM_Vacation`, column `IsApproved`
- No role needs read-only access here, but having read/write access allows the role to approve vacations

Create a **Vacation Configuration**.
- **Total Days** is the amount of vacation days in a year.
- **Carryover Time** is an amount of days after the start of a new year where the user can still use last year's vacation days.

Create a **Working Week**.
- Mark the days where the user is working. Any others will not be regarded when calculating vacation time.

In User/Contact, add your configs to your users.  
This will fill the *Remaining Vacation Days* field.
Replacing the config will update the field by the difference.
### Usage
Open the **Vacation Calendar**.  
Select a day and fill out the info.
The vacation request will be created.

Any requested vacations can be clicked to open it in the same popup.  
When the vacation is marked *Approved* and saved:
- It can no longer be modified.
- The employee's *Remaining Vacation Days* will be adjusted. Relevant for the calculation:
    - the vacation's start and end dates
    - the employee's *Working Week*
    - any *non-Business Days* configured for the Organisation (or *) within the time frame
### Common Issues
- When the server's timezone and iDempiere's timezone diverge, the calendar will show erratic behavior concerning the default values on dates.
- Adding non business days into the timeframe of existing vacation will not refund vacation days. Make sure to add non business days before approving any vacation, or you will need to recalculate vacation days.
