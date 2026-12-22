package de.schoenbeck.vacationmgr.process;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.adempiere.base.annotation.Process;
import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

@Process
public class NewYearProcess extends SvrProcess {

	@Override
	protected void prepare() {}

	@Override
	protected String doIt() throws Exception {
		// for each user:
		// pass current vacation to carryover
		// set current vacation to config default
		final String sql = """
				UPDATE AD_User SET
				SBVM_LastCarryover = now(),
				SBVM_CarryoverDays = GREATEST(SBVM_RemainingDays, 0),
				SBVM_RemainingDays = (
					SELECT LEAST(conf.SBVM_TotalDays, SBVM_RemainingDays+conf.SBVM_TotalDays)
					FROM SBVM_VacationConfiguration conf
					WHERE conf.SBVM_VacationConfiguration_ID = AD_User.SBVM_VacationConfiguration_ID
				)
				WHERE AD_Client_ID = ?
				AND (
					DATE_TRUNC('year', now()) <> DATE_TRUNC('year', SBVM_LastCarryover)
					OR SBVM_LastCarryover IS NULL
				)
				""";
		PreparedStatement ps = DB.prepareStatement(sql, get_TrxName());
		try {
			ps.setInt(1, getAD_Client_ID());
			ps.execute();
		} catch (SQLException e) {
			throw new AdempiereException(e);
		}
		
		return "@Success@";
	}
}
