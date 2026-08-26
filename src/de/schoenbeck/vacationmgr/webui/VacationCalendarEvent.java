package de.schoenbeck.vacationmgr.webui;

import org.zkoss.calendar.impl.SimpleCalendarEvent;

import de.schoenbeck.vacationmgr.model.MVacation;

public class VacationCalendarEvent extends SimpleCalendarEvent {
	
	private static final long serialVersionUID = -4874110575461193279L;
	
	final int vacationID;
	
	public VacationCalendarEvent (MVacation vac) {
		vacationID = vac.get_ID();
		
		setBeginDate(vac.getStartDate());
		setEndDate(vac.getEndDate());
		
		setContent(vac.getUser().getValue());
		
		if (vac.isApproved())
			setContentColor("#1FD12E");
	}
}
