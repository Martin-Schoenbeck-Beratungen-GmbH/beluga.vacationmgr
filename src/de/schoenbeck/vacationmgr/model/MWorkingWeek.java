package de.schoenbeck.vacationmgr.model;

import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class MWorkingWeek extends X_SBVM_WorkingWeek {

	private static final long serialVersionUID = 897086393691041920L;

	public MWorkingWeek(Properties ctx, int SBVM_WorkingWeek_ID, String trxName) {
		super(ctx, SBVM_WorkingWeek_ID, trxName);
	}

	public MWorkingWeek(Properties ctx, int SBVM_WorkingWeek_ID, String trxName, String... virtualColumns) {
		super(ctx, SBVM_WorkingWeek_ID, trxName, virtualColumns);
	}

	public MWorkingWeek(Properties ctx, String SBVM_WorkingWeek_UU, String trxName) {
		super(ctx, SBVM_WorkingWeek_UU, trxName);
	}

	public MWorkingWeek(Properties ctx, String SBVM_WorkingWeek_UU, String trxName, String... virtualColumns) {
		super(ctx, SBVM_WorkingWeek_UU, trxName, virtualColumns);
	}

	public MWorkingWeek(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	
	public Set<DayOfWeek> getWorkingDays() {
		HashSet<DayOfWeek> rtn = new HashSet<>();
		
		if (isOnMonday()) rtn.add(DayOfWeek.MONDAY);
		if (isOnTuesday()) rtn.add(DayOfWeek.TUESDAY);
		if (isOnWednesday()) rtn.add(DayOfWeek.WEDNESDAY);
		if (isOnThursday()) rtn.add(DayOfWeek.THURSDAY);
		if (isOnFriday()) rtn.add(DayOfWeek.FRIDAY);
		if (isOnSaturday()) rtn.add(DayOfWeek.SATURDAY);
		if (isOnSunday()) rtn.add(DayOfWeek.SUNDAY);
		
		return rtn;
	}
}
