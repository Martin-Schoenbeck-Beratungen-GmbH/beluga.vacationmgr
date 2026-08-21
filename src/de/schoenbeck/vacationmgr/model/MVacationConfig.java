package de.schoenbeck.vacationmgr.model;

import java.sql.ResultSet;
import java.util.Properties;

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
	
}
