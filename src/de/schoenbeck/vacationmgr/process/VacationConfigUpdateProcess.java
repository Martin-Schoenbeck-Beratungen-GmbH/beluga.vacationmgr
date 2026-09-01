package de.schoenbeck.vacationmgr.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

import org.adempiere.base.annotation.Process;
import org.compiere.model.MUser;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

import de.schoenbeck.vacationmgr.model.MVacation;
import de.schoenbeck.vacationmgr.model.MVacationConfig;
import de.schoenbeck.vacationmgr.model.SBVMModelFactory;

/**
 * Update all users' remaining vacation days, by recalculating them.
 */
@Process
public class VacationConfigUpdateProcess extends SvrProcess {
	/** Pass AD_User_IDs to limit to specific user(s). */
	int[] userIDs = {};
	/** Pass AD_Org_ID to limit to users from specific Org. */
	int orgID = 0;
	
	@Override
	protected void prepare() {
		for (var p : getParameter()) {
			switch (p.getParameterName()) {
			case "AD_User_ID": userIDs = p.getParameterAsIntArray(); break;
			case "AD_Org_ID": orgID = p.getParameterAsInt(); break;
			}
		}
	}

	@Override
	protected String doIt() throws Exception {
		
		// Get all users, depending on parameters
		List<MUser> targetUsers = getUsers();
		
		for (var u : targetUsers)
			//TODO: may want to dispatch this function asynchronously, this will be slow
			recalculateUser(u);
		
		return "@Success@";
	}
	
	/**
	 * Fetch list of users depending on the passed parameters.
	 * @return
	 * @throws SQLException 
	 */
	private List<MUser> getUsers() throws SQLException {
		LinkedList<MUser> rtn = new LinkedList<>();
		
		final String baseSQL = "SELECT * FROM AD_User WHERE AD_Client_ID = ? ";
		StringBuilder sql = new StringBuilder(baseSQL);
		LinkedList<Object> args = new LinkedList<>();
		args.add(getAD_Client_ID());
		
		if (userIDs.length > 0) {
			sql.append("AND AD_User_ID IN (");
			for (int id : userIDs) {
				sql.append("?,");
				args.add(id);
			}
			sql.deleteCharAt(sql.length()-1);
			sql.append(") ");
		}
		
		if (orgID > 0) {
			sql.append("AND AD_Org_ID = ? ");
			args.add(orgID);
		}
		
		PreparedStatement ps = DB.prepareStatement(sql.toString(), get_TrxName());
		ResultSet rs = null;
		try {
			DB.setParameters(ps, args);
			rs = ps.executeQuery();
			while (rs.next())
				rtn.add(new MUser(getCtx(), rs, get_TrxName()));
		} finally {
			DB.close(rs, ps);
		}
		
		return rtn;
	}
	
	private void recalculateUser(MUser u) throws SQLException {
		int confID = u.get_ValueAsInt(SBVMModelFactory.MUSER_COLUMNNAME_SBVM_VacationConfig_ID);
		if (confID <= 0)
			return;
		
		MVacationConfig userVacationConfig = new MVacationConfig(getCtx(), confID, get_TrxName());
		
		// Get a set of all years defined in all calendars used by the tenant, to loop over later
		List<String> calendarYears = new LinkedList<>();
		
		final String calendarSQL = """
				SELECT DISTINCT FiscalYear
				FROM C_Year y
				WHERE AD_Client_ID=?
				AND FiscalYear IN (
					SELECT DISTINCT CAST(DATE_PART('year', v.startdate) AS TEXT)
					FROM SBVM_Vacation v
					WHERE v.AD_User_ID=?
					AND v.IsApproved='Y'
				)
				ORDER BY 1
				""";
		PreparedStatement ps = DB.prepareStatement(calendarSQL, get_TrxName());
		ResultSet rs = null;
		try {
			ps.setInt(1, getAD_Client_ID());
			ps.setInt(2, u.get_ID());
			rs = ps.executeQuery();
			while (rs.next()) {
				calendarYears.add(rs.getString(1));
			}
		} finally {
			DB.close(rs, ps);
		}
		
		// Reset user's vacation days
		final BigDecimal vacationConfigDays = new MVacationConfig(getCtx(), u.get_ValueAsInt(SBVMModelFactory.MUSER_COLUMNNAME_SBVM_VacationConfig_ID), get_TrxName()).getSBVM_TotalDays();
		BigDecimal vacationDaysInYear = vacationConfigDays;
		BigDecimal vacationDaysCarryover = Env.ZERO;
		
		// Walk through vacation and rebuild plausible vacation days. This will be heuristic.
		for (String year : calendarYears) {
			final String vacationSQL = """
					SELECT *
					FROM SBVM_Vacation
					WHERE AD_User_ID = ?
					AND extract(YEAR from startDate) = ?
					AND IsApproved='Y'
					""";
			PreparedStatement ps1 = DB.prepareStatement(vacationSQL, get_TrxName());
			ResultSet rs1 = null;
			try {
				ps1.setInt(1, u.get_ID());
				ps1.setString(2, year);
				rs1 = ps1.executeQuery();
				while (rs1.next()) {
					MVacation vac = new MVacation(getCtx(), rs1, get_TrxName());
					
					boolean useCarryover = vac.getStartDate().toLocalDateTime().getDayOfYear() <= userVacationConfig.getSBVM_CarryoverTime().intValue();
					BigDecimal vacationCost = vac.getVacationDays();
					
					if (useCarryover) {
						BigDecimal usedCarryoverTime = vacationCost.min(vacationDaysCarryover);
						vacationCost = vacationCost.subtract(usedCarryoverTime);
						vacationDaysCarryover = vacationDaysCarryover.subtract(usedCarryoverTime);
					}
					
					vacationDaysInYear = vacationDaysInYear.subtract(vacationCost);
				}
			} finally {
				DB.close(rs, ps);
			}
			
			vacationDaysCarryover = vacationDaysInYear;
			vacationDaysInYear = vacationConfigDays;
		}
		
		u.set_ValueOfColumn(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays, vacationDaysInYear);
		u.set_ValueOfColumn(SBVMModelFactory.MUSER_COLUMNNAME_CarryoverDays, vacationDaysCarryover);
		
		u.saveEx();
	}
}
