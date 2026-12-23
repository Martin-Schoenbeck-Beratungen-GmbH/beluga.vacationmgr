package de.schoenbeck.vacationmgr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;

import org.compiere.model.MUser;
import org.compiere.model.Query;
import org.compiere.util.Env;

public class MVacationConfig extends X_SBVM_VacationConfiguration {

	private static final long serialVersionUID = -4402315362474483651L;

	public MVacationConfig(Properties ctx, int SBVM_VacationConfiguration_ID, String trxName,
			String... virtualColumns) {
		super(ctx, SBVM_VacationConfiguration_ID, trxName, virtualColumns);
	}

	public MVacationConfig(Properties ctx, int SBVM_VacationConfiguration_ID, String trxName) {
		super(ctx, SBVM_VacationConfiguration_ID, trxName);
	}

	public MVacationConfig(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	public MVacationConfig(Properties ctx, String SBVM_VacationConfiguration_UU, String trxName,
			String... virtualColumns) {
		super(ctx, SBVM_VacationConfiguration_UU, trxName, virtualColumns);
	}

	public MVacationConfig(Properties ctx, String SBVM_VacationConfiguration_UU, String trxName) {
		super(ctx, SBVM_VacationConfiguration_UU, trxName);
	}
	
	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		
		if (!success) super.afterSave(newRecord, success);
		
		if (!newRecord) {
			BigDecimal difference = (BigDecimal) get_ValueDifference(COLUMNNAME_SBVM_TotalDays);
			if (difference != null && difference.compareTo(Env.ZERO) != 0) {
				List<MUser> usersInUse = new Query(getCtx(), MUser.Table_Name, COLUMNNAME_SBVM_VacationConfiguration_ID + "=?", get_TrxName())
						.setClient_ID()
						.setParameters(get_ID())
						.list();
				
				for (var u : usersInUse) {
					BigDecimal remaining = (BigDecimal) u.get_Value(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays);
					u.set_ValueOfColumn(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays, remaining.add(difference));
					u.saveEx(get_TrxName());
				}
			}
		}
		
		return super.afterSave(newRecord, success);
	}
}
