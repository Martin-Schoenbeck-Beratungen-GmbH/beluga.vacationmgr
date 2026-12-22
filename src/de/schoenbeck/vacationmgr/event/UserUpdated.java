package de.schoenbeck.vacationmgr.event;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

import org.adempiere.base.event.AbstractEventHandler;
import org.adempiere.base.event.IEventManager;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MUser;
import org.compiere.util.Env;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.event.Event;

import de.schoenbeck.vacationmgr.model.MVacationConfig;
import de.schoenbeck.vacationmgr.model.SBVMModelFactory;

@Component(
    service = org.osgi.service.event.EventHandler.class,
    immediate = true
)
public class UserUpdated extends AbstractEventHandler {
	
	@Override
	protected void doHandleEvent(Event event) {
		if (!(getPO(event) instanceof MUser))
			throw new AdempiereException("User Update Event did not pass MUser object!");
		
		MUser user = (MUser) getPO(event);
		// Check only for new vacation config
		if (!user.is_ValueChanged(MVacationConfig.COLUMNNAME_SBVM_VacationConfiguration_ID))
			return;
		
		// Pick out the old and new configs
		int newConfigID = user.get_ValueAsInt(MVacationConfig.COLUMNNAME_SBVM_VacationConfiguration_ID);
		MVacationConfig newConfig = newConfigID > 0 ? new MVacationConfig(Env.getCtx(), newConfigID, user.get_TrxName()) : null;
		int oldConfigID = user.get_ValueOldAsInt(MVacationConfig.COLUMNNAME_SBVM_VacationConfiguration_ID);
		MVacationConfig oldConfig = oldConfigID > 0 ? new MVacationConfig(Env.getCtx(), oldConfigID, user.get_TrxName()) : null;
		
		// Get the difference between the old and new totals
		BigDecimal oldConfigTotal = oldConfig != null ? oldConfig.getSBVM_TotalDays() : Env.ZERO;
		BigDecimal newConfigTotal = newConfig != null ? newConfig.getSBVM_TotalDays() : Env.ZERO;
		BigDecimal configDiff = newConfigTotal.subtract(oldConfigTotal);
		
		// Get the remaining days from the user
		Object daysRemainingRaw = user.get_Value(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays);
		BigDecimal daysRemaining = daysRemainingRaw instanceof BigDecimal ? (BigDecimal) daysRemainingRaw : oldConfigTotal;
		
		// Add the difference to the remaining days, then set it.
		// If the total was reduced, this also reduces the remaining days.
		BigDecimal newValue = configDiff.add(daysRemaining);
		user.set_ValueOfColumn(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays, newValue);
		
		// Set the last carryover date if it was never set before
		if (user.get_Value(SBVMModelFactory.MUSER_COLUMNNAME_LAST_CARRYOVER) == null)
			user.set_ValueOfColumn(SBVMModelFactory.MUSER_COLUMNNAME_LAST_CARRYOVER, Timestamp.from(Instant.now()));
	}
	
	@Override
	protected void initialize() {
		registerTableEvent(IEventTopics.PO_BEFORE_NEW, MUser.Table_Name);
		registerTableEvent(IEventTopics.PO_BEFORE_CHANGE, MUser.Table_Name);
	}
	
    @Reference(cardinality = ReferenceCardinality.MANDATORY)
    public void bindEventManager(IEventManager eventManager) {
        super.bindEventManager(eventManager);
    }
    public void unbindEventManager(IEventManager eventManager) {
        super.unbindEventManager(null);
    }
}
