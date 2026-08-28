package de.schoenbeck.vacationmgr.event;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.adempiere.base.event.AbstractEventHandler;
import org.adempiere.base.event.IEventManager;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MPeriod;
import org.compiere.model.MPeriodControl;
import org.compiere.process.ProcessInfo;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.event.Event;

@Component(
	service = org.osgi.service.event.EventHandler.class,
	immediate = true
)
public class NewYearEventHandler extends AbstractEventHandler {

	@Override
	protected void doHandleEvent(Event event) {
		ProcessInfo info = getProcessInfo(event);
		MPeriod period = new MPeriod(Env.getCtx(), info.getRecord_ID(), null);
		var periodStart = period.getStartDate().toLocalDateTime();
		
		// Skip if
		// the process failed
		// the period wasn't the first in the year
		// the action wasn't opening
		if (
				info.isError()
				|| periodStart.getDayOfYear() != 1
				|| !isOpeningAction(info)
		)
			return;

		// for each user:
		// pass current vacation to carryover
		// set current vacation to config default
		final String sql = """
				UPDATE AD_User SET
				SBVM_CarryoverDays = SBVM_RemainingDays,
				SBVM_RemainingDays = (
					SELECT conf.SBVM_TotalDays
					FROM SBVM_VacationConfiguration conf
					WHERE conf.SBVM_VacationConfiguration_ID = AD_User.SBVM_VacationConfiguration_ID
				)
				WHERE AD_Client_ID = ?
				""";
		PreparedStatement ps = DB.prepareStatement(sql, null);
		try {
			ps.setInt(1, info.getAD_Client_ID());
			ps.execute();
		} catch (SQLException e) {
			throw new AdempiereException(e);
		}
	}

	/**
	 * 
	 * @param info - Process Info belonging to a PeriodStatus process
	 * @return Whether the target action was opening the period or not
	 */
	private boolean isOpeningAction(ProcessInfo info) {
		for (var p : info.getParameter()) {
			if ("PeriodAction".equals(p.getParameterName())
					&& MPeriodControl.PERIODACTION_OpenPeriod.equals(p.getParameter())) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void initialize() {
		// After open/close period process
//		registerProcessEvent(IEventTopics.AFTER_PROCESS, "org.compiere.process.PeriodStatus");
		
		/*
		 * FIXME: This event handler is extremely hard to control and will cause more harm than good.
		 * This desperately needs an elegant replacement. 
		 */
	}

	@Reference(cardinality = ReferenceCardinality.MANDATORY)
	public void bindEventManager(IEventManager eventManager) {
		super.bindEventManager(eventManager);
	}

	public void unbindEventManager(IEventManager eventManager) {
		super.unbindEventManager(null);
	}
}
