package de.schoenbeck.vacationmgr.process;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.compiere.model.MUser;
import org.compiere.model.MYear;
import org.compiere.model.Query;
import org.compiere.process.SvrProcess;

/**
 * Update all users' remaining vacation days, by recalculating them.
 */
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
	 */
	private List<MUser> getUsers() {
		StringBuilder where = new StringBuilder();
		LinkedList<Object> args = new LinkedList<>();
		
		if (userIDs.length > 0) {
			where.append("AD_User_ID IN ?");
			args.add(userIDs);
		}
		
		if (orgID > 0) {
			if (where.length() > 0) where.append(" AND ");
			where.append("AD_Org_ID = ?");
			args.add(orgID);
		}
		
		List<MUser> rtn = new Query(getCtx(), MUser.Table_Name, where.toString(), get_TrxName())
				.setClient_ID()
				.setParameters(args)
				.list();
		return rtn;
	}
	
	private void recalculateUser(MUser u) {
		// TODO: implement!
		
		// Get a set of all years defined in all calendars used by the tenant, to loop over later
		Set<String> calendarYears = new Query(getCtx(), MYear.Table_Name, "", get_TrxName())
				.setClient_ID()
				.setOrderBy("1")
				.list()
				.stream()
				.map(e -> ((MYear)e).getFiscalYear())
				.collect(Collectors.toSet())
				;
		
		// Reset user's vacation days
		// Walk through vacation and rebuild plausible vacation days. This will be heuristic.
	}
}
