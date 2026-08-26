package de.schoenbeck.vacationmgr.webui;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;
import java.util.TimeZone;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.idempiere.ui.zk.annotation.Form;
import org.zkoss.calendar.Calendars;
import org.zkoss.calendar.event.CalendarsEvent;
import org.zkoss.calendar.impl.SimpleCalendarModel;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.Label;
import org.zkoss.zul.Vlayout;

import de.schoenbeck.vacationmgr.model.MVacation;

@Form
public class VacationCalendarFormController implements IFormController, EventListener<Event> {

	public static final String FORM_KEY = "de.schoenbeck.vacationmgr.VacationCalendarForm";
	private VacationCalendarForm form;
	private Properties ctx = Env.getCtx();
	private String trxname = null;

	public VacationCalendarFormController() {
		form = new VacationCalendarForm();
		initForm(form);
	}

	@Override
	public ADForm getForm() {
		return form;
	}

	@Override
	public void onEvent(Event event) throws Exception {
		// Handle events here
		String type = event.getName();
		
		// Create Event
		if (type.equals(CalendarsEvent.ON_EVENT_CREATE) && !Env.isReadOnlySession()) {
			if (event instanceof CalendarsEvent) {
				CalendarsEvent calendarsEvent = (CalendarsEvent) event;
				VacationPopup requestWin = new VacationPopup(calendarsEvent, this.form);
				SessionManager.getAppDesktop().showWindow(requestWin);
			}
		}
		else if (type.equals(CalendarsEvent.ON_DAY_CLICK) && ! Env.isReadOnlySession()) {
			if (event.getData() instanceof Date date) {
				CalendarsEvent calendarsEvent = new CalendarsEvent(CalendarsEvent.ON_EVENT_CREATE, event.getTarget(), null, date, date, 0, 0, 0, 0);
				VacationPopup requestWin = new VacationPopup(calendarsEvent, this.form);
				SessionManager.getAppDesktop().showWindow(requestWin);
			}
		}
		
		// Move Event
		else if (type.equals(CalendarsEvent.ON_EVENT_UPDATE)) {
			if (event instanceof CalendarsEvent) {
				moveVacation((CalendarsEvent) event);
				updateModel();
			}
		}
		
		// Open Event
//		else if (type.equals(CalendarsEvent.ON_EVENT_EDIT))
		
		//TODO: add previous / next page buttons
		//TODO: add refresh button
	}

	private class VacationCalendarForm extends CustomForm {
		private static final long serialVersionUID = 8185017676759215454L;

		Vlayout content = new Vlayout();
		Hlayout toolbar = new Hlayout();
		
		Calendars calendar = new Calendars();
	}

	private void initForm(VacationCalendarForm form) {
		ZKUpdateUtil.setWidth(form, "100%");
		ZKUpdateUtil.setHeight(form, "100%");

		// Stack Panel
		ZKUpdateUtil.setWidth(form.content, "100%");
		ZKUpdateUtil.setHeight(form.content, "100%");
		form.appendChild(form.content);

		// Toolbar
		ZKUpdateUtil.setWidth(form.toolbar, "100%");
		form.content.appendChild(form.toolbar);
		//FIXME:remove
		Label debugLabel = new Label("Content in der Toolbar");
		form.toolbar.appendChild(debugLabel);
		
		// Calendar
		ZKUpdateUtil.setWidth(form.calendar, "100%");
		ZKUpdateUtil.setVflex(form.calendar, "1");
		TimeZone timezone = SessionManager.getAppDesktop().getClientInfo().timeZone;
		form.calendar.addTimeZone(timezone.getID(), timezone);
		
		form.calendar.setMold("month");
		
		form.calendar.addEventListener(CalendarsEvent.ON_EVENT_CREATE, this);
		form.calendar.addEventListener(CalendarsEvent.ON_EVENT_EDIT, this);
		form.calendar.addEventListener(CalendarsEvent.ON_EVENT_UPDATE, this);
		form.calendar.addEventListener(CalendarsEvent.ON_DAY_CLICK, this);
		form.content.appendChild(form.calendar);
		
		updateModel();
	}
	
	/**
	 * Moves a given Event to a new time frame.
	 * @param event - Holds both the vacationID as well as the new time frame.
	 */
	private void moveVacation(CalendarsEvent target) {
		if ( !(target.getCalendarEvent() instanceof VacationCalendarEvent) )
			return;
		VacationCalendarEvent event = (VacationCalendarEvent) target.getCalendarEvent();
		
		if (event.vacationID <= 0)
			return;
		MVacation vac = new MVacation(ctx, event.vacationID, trxname);
		
		if (vac.isApproved()) {
			Dialog.warn(0, Msg.getMsg(ctx, "SBVM_ApprovedCannotMove"));
			return;
		}
		
		vac.setStartDate(target.getBeginDate());
		vac.setEndDate(target.getEndDate());
		vac.saveEx();
	}

	private void updateModel() {
		// Prepare new model
		SimpleCalendarModel scm = (SimpleCalendarModel) form.calendar.getModel();
		if (scm == null) {
			scm = new SimpleCalendarModel();
			form.calendar.setModel(scm);
		} else {
			scm.clear();
		}
		
		// FIXME: Calculate start and end date, to limit the amount of events to load
//		GregorianCalendar cal = new GregorianCalendar();
//		cal.setTime(form.calendar.getCurrentDate());
//		cal.set(Calendar.HOUR, 0);
//		cal.set(Calendar.MINUTE, 0);
//		cal.set(Calendar.SECOND, 0);
//		cal.set(Calendar.MILLISECOND, 0);
//		cal.set(Calendar.DAY_OF_MONTH, 1);
//		cal.add(Calendar.DAY_OF_MONTH, -7);
//		Timestamp startDate = new Timestamp(cal.getTimeInMillis());
//		cal.add(Calendar.MONTH, 1);
//		cal.add(Calendar.DAY_OF_MONTH, 14);
//		Timestamp endDate = new Timestamp (cal.getTimeInMillis());
		
		// Add all entries to calendar model
		for (var e : getVacation())
			scm.add(e);
		
		// Redraw
		form.calendar.invalidate();
	}
	
	private List<VacationCalendarEvent> getVacation() {
		final String baseSQL = "SELECT * FROM " + MVacation.Table_Name + " WHERE AD_Client_ID=? ";
		StringBuilder sql = new StringBuilder(baseSQL);
		LinkedList<Object> args = new LinkedList<>();
		args.add(Env.getAD_Client_ID(ctx));
		
		// TODO: If Org_ID is given, limit to specific Org
		
		// TODO: limit to time frame to reduce memory usage
		
		LinkedList<VacationCalendarEvent> rtn = new LinkedList<>();
		PreparedStatement ps = DB.prepareStatement(sql.toString(), trxname);
		ResultSet rs = null;
		try {
			DB.setParameters(ps, args);
			rs = ps.executeQuery();
			while (rs.next()) {
				MVacation vac = new MVacation(Env.getCtx(), rs, trxname);
				rtn.add(new VacationCalendarEvent(vac));
			}
		} catch (SQLException e) {
			throw new AdempiereException("Error connection to DB while loading vacation");
		} finally {
			DB.close(rs, ps);
		}
		
		return rtn;
	}
}
