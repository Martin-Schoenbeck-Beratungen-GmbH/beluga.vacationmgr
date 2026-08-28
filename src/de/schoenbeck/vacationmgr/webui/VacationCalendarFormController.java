package de.schoenbeck.vacationmgr.webui;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;
import java.util.TimeZone;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MColumn;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.idempiere.ui.zk.annotation.Form;
import org.zkoss.calendar.Calendars;
import org.zkoss.calendar.event.CalendarsEvent;
import org.zkoss.calendar.impl.SimpleCalendarModel;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.ListModelArray;
import org.zkoss.zul.Style;
import org.zkoss.zul.Vlayout;

import de.schoenbeck.vacationmgr.model.MVacation;

@Form
public class VacationCalendarFormController implements IFormController, EventListener<Event> {

	public static final String FORM_KEY = "de.schoenbeck.vacationmgr.webui.VacationCalendarFormController";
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
			if (event instanceof CalendarsEvent e) {
				VacationPopup popup = new VacationPopup(e, this);
				SessionManager.getAppDesktop().showWindow(popup);
			}
		}
		else if (type.equals(CalendarsEvent.ON_DAY_CLICK) && ! Env.isReadOnlySession()) {
			if (event.getData() instanceof Date date) {
				CalendarsEvent calendarsEvent = new CalendarsEvent(CalendarsEvent.ON_EVENT_CREATE, event.getTarget(), null, date, date, 0, 0, 0, 0);
				VacationPopup popup = new VacationPopup(calendarsEvent, this);
				SessionManager.getAppDesktop().showWindow(popup);
			}
		}
		
		// Move Event
		else if (type.equals(CalendarsEvent.ON_EVENT_UPDATE)) {
			if (event instanceof CalendarsEvent e) {
				moveVacation(e);
				updateModel();
			}
		}
		
		// Open Event
		else if (type.equals(CalendarsEvent.ON_EVENT_EDIT)) {
			if (event instanceof CalendarsEvent e) {
				VacationPopup popup = new VacationPopup(e, this);
				SessionManager.getAppDesktop().showWindow(popup);
			}
		}
	}

	protected class VacationCalendarForm extends CustomForm {
		private static final long serialVersionUID = 8185017676759215454L;

		Vlayout content = new Vlayout();
		Hlayout toolbar = new Hlayout();
		
		Button nextBtn = new Button();
		Button previousBtn = new Button();
		Button reloadBtn = new Button();
		
		WTableDirEditor orgSelector = null;
		Combobox approvedSelector = null;
		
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
		ZKUpdateUtil.setHeight(form.toolbar, "35px");
		form.toolbar.setStyle("margin-top: 5px");
		form.content.appendChild(form.toolbar);
		
		form.previousBtn.addActionListener(evt -> {form.calendar.previousPage(); updateModel();});
		form.previousBtn.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(),"PreviousPage")));
		form.toolbar.appendChild(form.previousBtn);
		
		form.nextBtn.addActionListener(evt -> {form.calendar.nextPage(); updateModel();});
		form.nextBtn.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(),"NextPage")));
		form.toolbar.appendChild(form.nextBtn);
		
		form.reloadBtn.addActionListener(evt -> updateModel());
		form.reloadBtn.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(),"Refresh")));
		form.toolbar.appendChild(form.reloadBtn);
		
		// Org Selector
		MColumn mcol = MColumn.get(ctx, MOrg.Table_Name, MOrg.COLUMNNAME_AD_Org_ID);
		MLookup lookup;
		try {
			lookup = MLookupFactory.get(ctx, 0, mcol.getAD_Column_ID(), DisplayType.TableDir, Env.getLanguage(ctx), mcol.getColumnName(), mcol.getAD_Reference_Value_ID(), false, "");			
		} catch (Exception e) {
			throw new AdempiereException(e);
		}
		form.orgSelector = new WTableDirEditor(MVacation.COLUMNNAME_AD_Org_ID, true, false, true, lookup);
		form.orgSelector.setValue(Env.getAD_Org_ID(ctx));
		form.toolbar.appendChild(form.orgSelector.getComponent());
		form.orgSelector.addValueChangeListener(val -> updateModel());
		
		// Approved Selector
		final String[] approvedOptions = {
			"",
			Msg.getElement(ctx, "IsApproved"),
			Msg.getMsg(ctx, "NotApproved")
		};
		form.approvedSelector = new Combobox();
		form.approvedSelector.setModel(new ListModelArray<String>(approvedOptions, true));
		form.approvedSelector.addEventListener(Events.ON_CHANGE, evt -> updateModel());
		form.toolbar.appendChild(form.approvedSelector);
		
		// Calendar
		ZKUpdateUtil.setWidth(form.calendar, "100%");
		ZKUpdateUtil.setVflex(form.calendar, "1");
		
		form.calendar.addSclass("vacation-calendar");
		/** This style fixes an issue where the theme sets the calendar height to 300px */
		Style calendarHeight = new Style();
		calendarHeight.setContent("""
				.vacation-calendar .z-calendars-month-cnt {
			        min-height: 70svh;
			    }
				""");
		form.appendChild(calendarHeight);
		
		form.calendar.setMold("month");
		
		TimeZone timezone = SessionManager.getAppDesktop().getClientInfo().timeZone;
		form.calendar.addTimeZone(timezone.getID(), timezone);
		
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
		// Remove one day from end date, because the display is 1 bigger than the backend model
		Calendar cal = Calendar.getInstance();
		cal.setTime(target.getEndDate());
		cal.add(Calendar.DAY_OF_YEAR, -1);
		vac.setEndDate(new Date(cal.getTimeInMillis()));
		
		vac.saveEx();
	}

	protected void updateModel() {
		// Prepare new model
		SimpleCalendarModel scm = (SimpleCalendarModel) form.calendar.getModel();
		if (scm == null) {
			scm = new SimpleCalendarModel();
			form.calendar.setModel(scm);
		} else {
			scm.clear();
		}
		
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
		
		// Limit to time frame to reduce memory usage
		Calendar start = Calendar.getInstance();
		start.setTime(form.calendar.getBeginDate());
		start.add(Calendar.WEEK_OF_YEAR, -1);
		sql.append("AND enddate > ? ");
		args.add(new Timestamp(start.getTimeInMillis()));
		
		Calendar end = Calendar.getInstance();
		end.setTime(form.calendar.getEndDate());
		end.add(Calendar.WEEK_OF_YEAR, 1);
		sql.append("AND startdate < ? ");
		args.add(new Timestamp(end.getTimeInMillis()));
		
		// OPTIONAL: If Org_ID is given, limit to specific Org
		int org = form.orgSelector.getValue() != null ? (int) form.orgSelector.getValue() : 0;
		if (org > 0) {
			sql.append("AND AD_Org_ID=? ");
			args.add(org);
		}
		
		// OPTIONAL: Limit to "approved" or "not approved"
		int selection = form.approvedSelector.getSelectedIndex();
		if (selection == 1 || selection == 2) {
			sql.append("AND IsApproved=? ");
			args.add( selection == 1 ? "Y" : "N" );
		}
		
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
			throw new AdempiereException("Error connecting to DB while loading vacation");
		} finally {
			DB.close(rs, ps);
		}
		
		return rtn;
	}
}
