package de.schoenbeck.vacationmgr.model;

import java.sql.ResultSet;

import org.adempiere.base.AbstractModelFactory;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.osgi.service.component.annotations.Component;

@Component(
    property = {"service.ranking:Integer=100"},
    service = org.adempiere.base.IModelFactory.class
)
public class SBVMModelFactory extends AbstractModelFactory {
	
	// Additional fields added to AD_User
	public final static String MUSER_COLUMNNAME_SBVM_VacationConfig_ID = "sbvm_vacationconfiguration_id";
	public final static String MUSER_COLUMNNAME_WorkWeek_ID = "SBVM_WorkingWeek_ID";
	public final static String MUSER_COLUMNNAME_RemainingDays = "sbvm_remainingdays";
	public final static String MUSER_COLUMNNAME_CarryoverDays = "sbvm_carryoverdays";
	public final static String MUSER_COLUMNNAME_LAST_CARRYOVER = "SBVM_LastCarryover";

	@Override
	public Class<?> getClass(String tableName) {
		switch(tableName) {
		case MVacation.Table_Name: return MVacation.class;
		case MVacationConfig.Table_Name: return MVacationConfig.class;
		case MWorkingWeek.Table_Name: return MWorkingWeek.class;
		}
		return null;
	}
	
    @Override
    public PO getPO(String tableName, int Record_ID, String trxName) {
        switch(tableName) {
		case MVacation.Table_Name: return new MVacation(Env.getCtx(), Record_ID, trxName);
		case MVacationConfig.Table_Name: return new MVacationConfig(Env.getCtx(), Record_ID, trxName);
		case MWorkingWeek.Table_Name: return new MWorkingWeek(Env.getCtx(), Record_ID, trxName);
		}
		return null;
    }

    @Override
    public PO getPO(String tableName, ResultSet rs, String trxName) {
        switch(tableName) {
		case MVacation.Table_Name: return new MVacation(Env.getCtx(), rs, trxName);
		case MVacationConfig.Table_Name: return new MVacationConfig(Env.getCtx(), rs, trxName);
		case MWorkingWeek.Table_Name: return new MWorkingWeek(Env.getCtx(), rs, trxName);
		}
		return null;
    }
}
