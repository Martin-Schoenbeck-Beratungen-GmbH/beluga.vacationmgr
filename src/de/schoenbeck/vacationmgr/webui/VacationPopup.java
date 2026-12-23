package de.schoenbeck.vacationmgr.webui;

import java.math.BigDecimal;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.component.ToolBarButton;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.theme.ITheme;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.Icon;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.I_AD_Column_Access;
import org.compiere.model.Lookup;
import org.compiere.model.MColumn;
import org.compiere.model.MColumnAccess;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.Query;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.zkoss.calendar.event.CalendarsEvent;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;

import de.schoenbeck.vacationmgr.model.MVacation;
import de.schoenbeck.vacationmgr.model.SBVMModelFactory;

public class VacationPopup extends Window implements EventListener<Event> {

	private static final long serialVersionUID = -3121744018511303783L;
	
	/** If true, no editing of details is allowed */
	private boolean m_readOnly;
	/** If the vacation is already approved */
	private boolean m_isApproved = false;
	
	VacationCalendarEvent event;

	/** Input field for the User taking the vacation */
	private WTableDirEditor field_ADUser;
	/** Input fields for the vacation's time window */
	private Datebox field_startDate, field_endDate;
	/** Row "Partial Vacation Day" with label and checkbox; ref necessary for conditional visibility */
	private Row rowPartialVacationDay;
	/** Input field to designate if this vacation is only half a vacation day */
	private Checkbox field_isPartialVacationDay;
	/** Input field for an optional description */
	private Textbox field_description;
	/** Input field designating approval */
	private Checkbox field_isApproved;

	/** Save the model record */
	private ConfirmPanel field_confirmButton;
	/** Delete the model record */
	private Button field_rmButton;

	public VacationPopup(CalendarsEvent e, VacationCalendarFormController parent) {
		super();
		
		this.setFireWindowCloseEventOnDetach(true);
		this.addEventListener(DialogEvents.ON_WINDOW_CLOSE, evt -> {parent.updateModel();});
		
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
		// The vacation is already approved
		if (event.vacationID > 0 && new MVacation(ctx, event.vacationID, null).isApproved())
			m_isApproved = true;
		
		// Build layout
		Grid grid = makeGrid(ctx, event);
		
		this.appendChild(grid);
	}
	
	private boolean isReadOnly(Properties ctx, VacationCalendarEvent event) {
		// The user's role cannot edit the vacation table
		if (!MRole.getDefault().canUpdate(
				Env.getAD_Client_ID(ctx), Env.getAD_Org_ID(ctx), 
				MVacation.Table_ID, 0, false))
			return true;
		
		return false;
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
		/** Get data from existing event */
		MVacation vac = event.vacationID > 0 ? new MVacation(ctx, event.vacationID, null) : null;
		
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
		// Blocked if read-only or update
		field_ADUser.setReadWrite(!m_readOnly && vac==null);
		ZKUpdateUtil.setWidth(field_ADUser.getComponent(), "90%");
		row.appendChild(field_ADUser.getComponent());
		
		if (vac != null)
			field_ADUser.setValue(vac.getAD_User_ID());
		else
			field_ADUser.setValue(Env.getAD_User_ID(ctx));
		
		// Start Date
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_StartDate));
		row.appendChild( lbl.rightAlign() );
		field_startDate = new Datebox();
		field_startDate.setDisabled(m_readOnly || m_isApproved);
		row.appendChild(field_startDate);
		
		if (vac != null)
			field_startDate.setValue(vac.getStartDate());
		else 
			field_startDate.setValue(event.getBeginDate());
		
		// End Date
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_EndDate));
		row.appendChild( lbl.rightAlign() );
		field_endDate = new Datebox();
		field_endDate.setDisabled(m_readOnly || m_isApproved);
		row.appendChild(field_endDate);
		
		if (vac != null)
			field_endDate.setValue(vac.getEndDate());
		else
			field_endDate.setValue(event.getEndDate());
		
		// Partial Vacation Day
		row = new Row();
		rowPartialVacationDay = row;
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_IsPartialVacationDay));
		row.appendChild( lbl.rightAlign() );
		field_isPartialVacationDay = new Checkbox();
		field_isPartialVacationDay.setDisabled(m_readOnly || m_isApproved);
		field_isPartialVacationDay.setChecked( vac != null && vac.isPartialVacationDay() );
		row.appendChild(field_isPartialVacationDay);
		
		// Conditional Visibility
		rowPartialVacationDay.setVisible(field_endDate.getValue().equals(field_startDate.getValue()));
		field_startDate.addEventListener(Events.ON_CHANGE, evt -> {
			rowPartialVacationDay.setVisible(field_endDate.getValue().equals(field_startDate.getValue()));
		});
		field_endDate.addEventListener(Events.ON_CHANGE, evt -> {
			rowPartialVacationDay.setVisible(field_endDate.getValue().equals(field_startDate.getValue()));
		});
		
		// Description
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_Description));
		row.appendChild( lbl.rightAlign() );
		field_description = new Textbox();
		field_description.setDisabled(m_readOnly || m_isApproved);
		row.appendChild(field_description);
		
		if (vac != null)
			field_description.setValue(vac.getDescription());
		
		// Is Approved
		row = new Row();
		rows.appendChild(row);
		lbl = new Label(Msg.getElement(ctx, MVacation.COLUMNNAME_IsApproved));
		row.appendChild( lbl.rightAlign() );
		field_isApproved = new Checkbox();
		
		boolean isnew = event.vacationID <= 0;
		// Cannot use MRole.getDefault().isColumnAccess, because that assumes exclusive access
		field_isApproved.setDisabled(isnew || !hasColumnAccessInclusive(
						MRole.getDefault().getAD_Role_ID(),
						MColumn.getColumn_ID(MVacation.Table_Name, MVacation.COLUMNNAME_IsApproved)));
		field_isApproved.setChecked(m_isApproved);
		row.appendChild(field_isApproved);
		
		// Confirm Button
		row = new Row();
		rows.appendChild(row);
		field_confirmButton = new ConfirmPanel();
		field_confirmButton.addActionListener(this);
		row.appendChild(field_confirmButton);
		
		// Remove Button
		field_rmButton = createButton("Delete", "Delete");
		field_rmButton.setDisabled(m_isApproved || event.vacationID <= 0);
		field_rmButton.addEventListener(Events.ON_CLICK, evt -> {
			Dialog.ask(0, "DeleteRecord?", answer -> {
				if (answer) {
					new MVacation(Env.getCtx(), event.vacationID, null).deleteEx(false);
					this.detach();
				}
			});
		});
        row.appendChild(field_rmButton);
		
		return grid;
	}
	
	/**
	 * Create new toolbar button
	 * @param name button name (BTNPREFIX+name)
	 * @param image image name (images/image+suffix) or iconSclass name (z-icon-image)
	 * @param tooltip
	 * @return {@link ToolBarButton}
	 */
	private Button createButton(String name, String image) {
    	Button btn = new Button();
    	btn.setName("btn"+name);
    	btn.setId(btn.getName());
    	if (image != null) 
    	{
    		if (ThemeManager.isUseFontIconForImage()) {
    			String iconSclass = Icon.getIconSclass(image);
    			btn.setIconSclass(iconSclass);
    			LayoutUtils.addSclass("font-icon-toolbar-button", btn);
    		} else {
    			Executions.createComponents(ThemeManager.getPreference(), this, null);
    			String size = Env.getContext(Env.getCtx(), ITheme.ZK_TOOLBAR_BUTTON_SIZE);
    			String suffix = "24.png";
    			if (!Util.isEmpty(size)) {
    				suffix = size + ".png";
    			}
    			btn.setImage(ThemeManager.getThemeResource("images/"+image + suffix));
    		}
    	}
    	LayoutUtils.addSclass("toolbar-button", btn);
    	
    	return btn;
	}
	
	@Override
	public void onEvent(Event event) throws Exception {
		if (m_readOnly)
			this.detach();
		else if (event.getTarget() == field_confirmButton.getButton(ConfirmPanel.A_OK)) {
			createOrUpdateVacation();
		}
	}
	
	private void createOrUpdateVacation() {
		MVacation vac = new MVacation(Env.getCtx(), event.vacationID, null);
		
		Integer userid = (Integer) field_ADUser.getValue();
		if (userid == null)
			throw new AdempiereException(Msg.getMsg(Env.getCtx(), "FillMandatory") + Msg.getElement(Env.getCtx(), MVacation.COLUMNNAME_AD_User_ID));
		vac.setAD_User_ID(userid);
		
		vac.setStartDate(field_startDate.getValue());
		vac.setEndDate(field_endDate.getValue());
		
		vac.setIsPartialVacationDay(field_isPartialVacationDay.isChecked());
		
		vac.setDescription(field_description.getValue());
		
		vac.setIsApproved(field_isApproved.isChecked());
		
		BigDecimal available = (BigDecimal) new MUser(Env.getCtx(), userid, null).get_Value(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays);
		boolean moreThanAvailable = vac.getVacationDays().compareTo(available) > 0; 
		
		if (moreThanAvailable) {
			String msg = Msg.getMsg(Env.getCtx(), "SBVM_MoreThanAvailableQuestion", new Object[] {vac.getVacationDays(), available});
			Dialog.ask(0, msg, answer -> {
				if (answer) {
					vac.saveEx();
					this.detach();
				}
			});
		} else {
			vac.saveEx();
			this.detach();
		}
	}
	
	private boolean hasColumnAccessInclusive(int ad_role_id, int ad_column_id) {
		MColumnAccess ad_column_access = new Query(Env.getCtx(), I_AD_Column_Access.Table_Name, "AD_Role_ID=? AND AD_Column_ID=?", null)
				.setParameters(ad_role_id, ad_column_id)
				.first();
		
		return ad_column_access != null && !ad_column_access.isReadOnly();
	}
}
