package de.schoenbeck.vacationmgr.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.Set;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MUser;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MVacation extends X_SBVM_Vacation {

	private static final long serialVersionUID = -5854784461353027415L;
	
	public MVacation(Properties ctx, int SBVM_Vacation_ID, String trxName) {
		super(ctx, SBVM_Vacation_ID, trxName);
	}
	public MVacation(Properties ctx, int SBVM_Vacation_ID, String trxName, String... virtualColumns) {
		super(ctx, SBVM_Vacation_ID, trxName, virtualColumns);
	}
	public MVacation(Properties ctx, String SBVM_Vacation_UU, String trxName) {
		super(ctx, SBVM_Vacation_UU, trxName);
	}
	public MVacation(Properties ctx, String SBVM_Vacation_UU, String trxName, String... virtualColumns) {
		super(ctx, SBVM_Vacation_UU, trxName, virtualColumns);
	}
	public MVacation(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	
	private MUser user = null;
	/**
	 * Lazy-loads the vacation's user model.
	 * @return MUser instance
	 */
	public MUser getUser () {
		if (user == null)
			user = new MUser(getCtx(), getAD_User_ID(), get_TrxName());
		return user;
	}
	
	@Override
	protected boolean beforeDelete() {
		//prevent deleting of approved vacation
		if (isApproved()) {
			log.saveError("Error", Msg.getMsg(getCtx(), "SBVM_ApprovedCannotBeDeleted"));
			return false;
		}
		return super.beforeDelete();
	}
	
	@Override
	protected boolean beforeSave(boolean newRecord) {
		boolean local_success = true;
		
		//TODO: if overlapping vacations exist, offer to merge them?
		
		if ( (!newRecord || isApproved()) && is_ValueChanged(COLUMNNAME_IsApproved))
			local_success = updateVacationDays();
		
		return local_success && super.beforeSave(newRecord);
	}
	
	private boolean updateVacationDays() {
		// get case info
		BigDecimal remaining = (BigDecimal) getUser().get_Value(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays);
		BigDecimal vacationDays = getVacationDays();
		
		Object vacationConfigID = getUser().get_Value(SBVMModelFactory.MUSER_COLUMNNAME_SBVM_VacationConfig_ID);
		if (vacationConfigID == null)
			throw new AdempiereException(Msg.getMsg(getCtx(), "SBVM_NoVacationConfig"));
		MVacationConfig userVacationConfig = new MVacationConfig(getCtx(), (int) vacationConfigID, get_TrxName());
		
		// use carryover days if possible
		boolean useCarryoverDays = getStartDate().toLocalDateTime().getDayOfYear() <= userVacationConfig.getSBVM_CarryoverTime().intValue();
		
		BigDecimal newRemainingDays;
		if (isApproved()) {
			if (useCarryoverDays) {
				// Get user's existing carryover
				var carryoverRaw = getUser().get_Value(SBVMModelFactory.MUSER_COLUMNNAME_CarryoverDays);
				BigDecimal carryover = carryoverRaw instanceof BigDecimal ? (BigDecimal) carryoverRaw : Env.ZERO;
				
				// Limit the used carryover to the vacation duration
				BigDecimal useCarryover = carryover.min(vacationDays);
				vacationDays = vacationDays.subtract(useCarryover);
				
				// Update carryover in vacation and user
				setSBVM_CarryoverUsed(useCarryover);
				getUser().set_Value(SBVMModelFactory.MUSER_COLUMNNAME_CarryoverDays, carryover.subtract(useCarryover));
			}
			newRemainingDays = remaining.subtract(vacationDays);
		} else {
			if (useCarryoverDays) {
				// Get user's existing carryover
				var carryoverRaw = getUser().get_Value(SBVMModelFactory.MUSER_COLUMNNAME_CarryoverDays);
				BigDecimal carryover = carryoverRaw instanceof BigDecimal ? (BigDecimal) carryoverRaw : Env.ZERO;
				
				// Reduce the amount of vacation days recovered by the recovered carryover
				vacationDays = vacationDays.subtract(getSBVM_CarryoverUsed());
				
				// Update carryover in vacation and user
				getUser().set_Value(SBVMModelFactory.MUSER_COLUMNNAME_CarryoverDays, carryover.add(getSBVM_CarryoverUsed()));
			}
			newRemainingDays = remaining.add(vacationDays);
		}
		
		getUser().set_Value(SBVMModelFactory.MUSER_COLUMNNAME_RemainingDays, newRemainingDays);
		return getUser().save();
	}
	
	/**
	 * Calculates the net amount of actual vacation days.
	 * This removes non-work days and non-business days.
	 * @return the amount of work days this vacation "costs"
	 */
	private BigDecimal getVacationDays () {
		if (getStartDate().equals(getEndDate()) && isPartialVacationDay())
			return new BigDecimal(0.5);
		
		Object workWeekConfigID = getUser().get_Value(SBVMModelFactory.MUSER_COLUMNNAME_WorkWeek_ID);
		if (workWeekConfigID == null)
			throw new AdempiereException(Msg.getMsg(getCtx(), "SBVM_NoWorkWeekConfig"));
		MWorkingWeek workWeekConfig = new MWorkingWeek(getCtx(), (int) workWeekConfigID, get_TrxName());
		
		LocalDate startDate = getStartDate().toLocalDateTime().toLocalDate();
	    LocalDate endDate = getEndDate().toLocalDateTime().toLocalDate();
	    Set<DayOfWeek> workingDays = workWeekConfig.getWorkingDays();

	    long duration = 0;

	    for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
	        if (workingDays.contains(date.getDayOfWeek())) {
	            duration++;
	        }
	    }
	    
	    // Pick non-business days that fall into the time frame and remove them.
	    final String nonbusinessSQL = """
	    		SELECT *
				FROM C_NonBusinessDay
				WHERE AD_Client_ID=?
				AND AD_Org_ID IN (0,?)
				AND date1 BETWEEN ? AND ?
				AND IsActive = 'Y'
	    		""";
	    PreparedStatement ps = DB.prepareStatement(nonbusinessSQL, get_TrxName());
	    ResultSet rs = null;
	    try {
			DB.setParameters(ps, new Object[] {
					user.getAD_Client_ID(),
					getAD_Org_ID(),
					getStartDate(),
					getEndDate()
					});
			rs = ps.executeQuery();
			
			while (rs.next()) {
				if (workingDays.contains( rs.getDate("date1").toLocalDate().getDayOfWeek() ))
					duration--;
			}
		} catch (SQLException e) {
			throw new AdempiereException(e);
		} finally {
			DB.close(rs, ps);
		}
		
		return new BigDecimal(duration);
	}
	
	/**
	 * API for work with java.util.Date, because that's what ZK generally uses.
	 * @param beginDate
	 */
	public void setStartDate(Date beginDate) {
		var time = Calendar.getInstance();
		time.setTime(beginDate);
		setStartDate(new Timestamp(time.getTimeInMillis()));
	}
	/**
	 * API for work with java.util.Date, because that's what ZK generally uses.
	 * @param endDate
	 */
	public void setEndDate(Date endDate) {
		var time = Calendar.getInstance();
		time.setTime(endDate);
		setEndDate(new Timestamp(time.getTimeInMillis()));
	}
}
