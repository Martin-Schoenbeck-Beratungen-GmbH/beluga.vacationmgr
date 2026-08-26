package de.schoenbeck.vacationmgr.webui;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Column;
import org.adempiere.webui.component.Columns;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.compiere.model.Lookup;
import org.compiere.model.MColumn;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRole;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.zkoss.calendar.event.CalendarsEvent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;

import de.schoenbeck.vacationmgr.model.MVacation;

public class VacationPopup extends Window implements EventListener<Event> {

	private static final long serialVersionUID = -3121744018511303783L;
	
	/** Parent VacationCalendarForm; required for pushing a refresh event after saving the event */
	private Window parent;
	
	/** If true, no editing of details is allowed */
	private boolean m_readOnly;
	
	VacationCalendarEvent event;

	/** Input field for the User taking the vacation */
	private WTableDirEditor field_ADUser;
	/** Input fields for the vacation's time window */
	private Datebox field_startDate, field_endDate;
	/** Input field to designate if this vacation is only half a vacation day */
	private Checkbox field_isPartialVacationDay;
	/** Input field for an optional description */
	private Textbox field_description;
	/** Input field designating approval */
	private Checkbox field_isApproved;

	private ConfirmPanel field_confirmButton;

	public VacationPopup(CalendarsEvent e, Window parent) {
		super();
		
		this.parent = parent;
		
		event = (VacationCalendarEvent) e.getCalendarEvent();
		
		if (event == null) {
			MVacation vac = new MVacation(Env.getCtx(), 0, null);
			event = new VacationCalendarEvent(vac);
			event.setBeginDate(e.getBeginDate());
			event.setEndDate(e.getEndDate());
		}
		
		Properties ctx = Env.getCtx();
		setTitle(Msg.getMsg(Env.getCtx(),"Event"));
		setAttribute(Window.MODE_KEY, Window.MODE_HIGHLIGHTED);
		if (!ThemeManager.isUseCSSForWindowSize()) {
			ZKUpdateUtil.setWindowWidthX(this, 400);
			ZKUpdateUtil.setWindowHeightX(this, 550);
		} else {
			addCallback(AFTER_PAGE_ATTACHED, t -> {
				ZKUpdateUtil.setCSSHeight(this);
				ZKUpdateUtil.setCSSWidth(this);
			});
		}
		this.setSclass("popup-dialog request-dialog");
		this.setBorder("normal");
		this.setShadow(true);
		this.setClosable(true);
		
		m_readOnly = isReadOnly(ctx, event);
		
		// Build layout
		Grid grid = makeGrid(ctx, event);
		
		this.appendChild(grid);
	}
	
	private boolean isReadOnly(Properties ctx, VacationCalendarEvent event) {
		// The user's role cannot edit the vacation table
		if (!MRole.getDefault().canUpdate(
				Env.getAD_Client_ID(ctx), Env.getAD_Org_ID(ctx), 
				MVacation.Table_ID, 0, false))
			return false;
		
		// The vacation is already approved
		if (event.vacationID > 0 && new MVacation(ctx, event.vacationID, null).isApproved())
			return false;
		
		return true;
	}
	
	private Grid makeGrid(Properties ctx, VacationCalendarEvent event) {
		Grid grid = GridFactory.newGridLayout();
		
		Columns cols = new Columns();
		grid.appendChild(cols);
		cols.appendChild(new Column());
		cols.appendChild(new Column());
		
		Rows rows = new Rows();
		grid.appendChild(rows);
		
		// Add fields
		Row row;
		Label lbl;
		MColumn mcol;
		Lookup lookup;
		
		// User
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_AD_User_ID));
		row.appendChild( lbl.rightAlign() );
		mcol = MColumn.get(ctx, MVacation.Table_Name, MVacation.COLUMNNAME_AD_User_ID);
		try {
			lookup = MLookupFactory.get(ctx, 0, mcol.getAD_Column_ID(), DisplayType.TableDir, Env.getLanguage(ctx), mcol.getColumnName(), mcol.getAD_Reference_Value_ID(), false, "(EXISTS (SELECT * FROM C_BPartner bp WHERE AD_User.C_BPartner_ID=bp.C_BPartner_ID AND bp.IsEmployee='Y') OR AD_User_ID=@#AD_User_ID@)");			
		} catch (Exception e) {
			throw new AdempiereException(e);
		}
		field_ADUser = new WTableDirEditor(MVacation.COLUMNNAME_AD_User_ID, true, false, true, lookup);
		field_ADUser.setValue(Env.getAD_User_ID(ctx));
		row.appendChild(field_ADUser.getComponent());
		
		// Start Date
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_StartDate));
		row.appendChild( lbl.rightAlign() );
		field_startDate = new Datebox();
		row.appendChild(field_startDate);
		//FIXME:
//		field_startDate.setValue(event.getBeginDate());
		
		// End Date
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_EndDate));
		row.appendChild( lbl.rightAlign() );
		field_endDate = new Datebox();
		row.appendChild(field_endDate);
		//FIXME:
//		field_endDate.setValue(event.getEndDate());
		
		// Partial Vacation Day
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_IsPartialVacationDay));
		row.appendChild( lbl.rightAlign() );
		field_isPartialVacationDay = new Checkbox();
		row.appendChild(field_isPartialVacationDay);
		
		// Description
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_Description));
		row.appendChild( lbl.rightAlign() );
		field_description = new Textbox();
		row.appendChild(field_description);
		
		// Is Approved
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_IsApproved));
		row.appendChild( lbl.rightAlign() );
		//FIXME: may need to always be disabled, requires adding another way to approve the vacation
		field_isApproved = new Checkbox();
		field_isApproved.setDisabled(event.vacationID > 0 && new MVacation(ctx, event.vacationID, null).isApproved());
		row.appendChild(field_isApproved);
		
		// Confirm Button
		row = new Row();
		rows.appendChild(row);
		field_confirmButton = new ConfirmPanel();
		field_confirmButton.addActionListener(this);
		row.appendChild(field_confirmButton);
		
		return grid;
	}
	
	@Override
	public void onEvent(Event event) throws Exception {
		if (m_readOnly)
			this.detach();
		else if (event.getTarget() == field_confirmButton.getButton(ConfirmPanel.A_OK)) {
			createOrUpdateVacation();
			Events.postEvent("onRefresh", parent, null);
			this.detach();
		}
	}
	
	private void createOrUpdateVacation() {
		MVacation vac = new MVacation(Env.getCtx(), event.vacationID, null);
		
		Integer userid = (Integer) field_ADUser.getValue();
		if (userid == null)
			throw new AdempiereException(); //FIXME: misses "mandatory" message
		vac.setAD_User_ID(userid);
		
		var time = Calendar.getInstance();
		time.setTime(field_startDate.getValue());
		vac.setStartDate(new Timestamp(time.getTimeInMillis()));
		
		time.setTime(field_endDate.getValue());
		vac.setEndDate(new Timestamp(time.getTimeInMillis()));
		
		vac.set_Partial(field_isPartialVacationDay.getValue() != null ? field_isPartialVacationDay.getValue() : false);
		
		vac.setDescription(field_description.getValue());
		
		vac.setIsApproved(field_isApproved.getValue() != null ? field_isApproved.getValue() : false);
		
		vac.saveEx();
	}
}
