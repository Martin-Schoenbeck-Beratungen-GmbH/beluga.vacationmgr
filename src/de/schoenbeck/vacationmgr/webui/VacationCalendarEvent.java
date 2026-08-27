package de.schoenbeck.vacationmgr.webui;

import java.util.Calendar;
import java.util.Date;

import org.zkoss.calendar.impl.SimpleCalendarEvent;

import de.schoenbeck.vacationmgr.model.MVacation;

public class VacationCalendarEvent extends SimpleCalendarEvent {
	
	private static final long serialVersionUID = -4874110575461193279L;
	
	final int vacationID;
	
	public VacationCalendarEvent (MVacation vac) {
		vacationID = vac.get_ID();
		
		setBeginDate(vac.getStartDate());
		
		if (vac.getEndDate() == null) {
			setEndDate(vac.getStartDate());
		} else {
			// Add one day to displayed endDate. Display breaks because time is 00:00
			var endDate = Calendar.getInstance();
			endDate.setTime(vac.getEndDate());
			endDate.add(Calendar.DAY_OF_YEAR, 1);
			setEndDate(new Date(endDate.getTimeInMillis()));
		}
		
		setContent(vac.getUser().getValue());
		
		if (vac.isApproved())
			setContentColor("#1FD12E");
	}
}
