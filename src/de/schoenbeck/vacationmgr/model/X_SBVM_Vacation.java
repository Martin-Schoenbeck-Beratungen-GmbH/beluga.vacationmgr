/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package de.schoenbeck.vacationmgr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for SBVM_Vacation
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="SBVM_Vacation")
public class X_SBVM_Vacation extends PO implements I_SBVM_Vacation, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260821L;

    /** Standard Constructor */
    public X_SBVM_Vacation (Properties ctx, int SBVM_Vacation_ID, String trxName)
    {
      super (ctx, SBVM_Vacation_ID, trxName);
      /** if (SBVM_Vacation_ID == 0)
        {
			setIsApproved (false);
// N
			setIsPartialVacationDay (false);
// N
			setSBVM_Vacation_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_Vacation (Properties ctx, int SBVM_Vacation_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_Vacation_ID, trxName, virtualColumns);
      /** if (SBVM_Vacation_ID == 0)
        {
			setIsApproved (false);
// N
			setIsPartialVacationDay (false);
// N
			setSBVM_Vacation_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_Vacation (Properties ctx, String SBVM_Vacation_UU, String trxName)
    {
      super (ctx, SBVM_Vacation_UU, trxName);
      /** if (SBVM_Vacation_UU == null)
        {
			setIsApproved (false);
// N
			setIsPartialVacationDay (false);
// N
			setSBVM_Vacation_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_Vacation (Properties ctx, String SBVM_Vacation_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_Vacation_UU, trxName, virtualColumns);
      /** if (SBVM_Vacation_UU == null)
        {
			setIsApproved (false);
// N
			setIsPartialVacationDay (false);
// N
			setSBVM_Vacation_ID (0);
        } */
    }

    /** Load Constructor */
    public X_SBVM_Vacation (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_SBVM_Vacation[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	@Deprecated(since="13") // use better methods with cache
	public org.compiere.model.I_AD_User getAD_User() throws RuntimeException
	{
		return (org.compiere.model.I_AD_User)MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_ID)
			.getPO(getAD_User_ID(), get_TrxName());
	}

	/** Set User/Contact.
		@param AD_User_ID User within the system - Internal or Business Partner Contact
	*/
	public void setAD_User_ID (int AD_User_ID)
	{
		if (AD_User_ID < 1)
			set_Value (COLUMNNAME_AD_User_ID, null);
		else
			set_Value (COLUMNNAME_AD_User_ID, Integer.valueOf(AD_User_ID));
	}

	/** Get User/Contact.
		@return User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_User_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set End Date.
		@param EndDate Last effective date (inclusive)
	*/
	public void setEndDate (Timestamp EndDate)
	{
		set_Value (COLUMNNAME_EndDate, EndDate);
	}

	/** Get End Date.
		@return Last effective date (inclusive)
	  */
	public Timestamp getEndDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_EndDate);
	}

	/** Set Approved.
		@param IsApproved Indicates if this document requires approval
	*/
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved()
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Partial Vacation Day.
		@param IsPartialVacationDay This is a partial vacation day. This is only relevant is start and end date are the same.
	*/
	public void setIsPartialVacationDay (boolean IsPartialVacationDay)
	{
		set_Value (COLUMNNAME_IsPartialVacationDay, Boolean.valueOf(IsPartialVacationDay));
	}

	/** Get Partial Vacation Day.
		@return This is a partial vacation day. This is only relevant is start and end date are the same.
	  */
	public boolean isPartialVacationDay()
	{
		Object oo = get_Value(COLUMNNAME_IsPartialVacationDay);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Carryover Days Used.
		@param SBVM_CarryoverUsed The amount of carryover days this vacation uses
	*/
	public void setSBVM_CarryoverUsed (BigDecimal SBVM_CarryoverUsed)
	{
		set_Value (COLUMNNAME_SBVM_CarryoverUsed, SBVM_CarryoverUsed);
	}

	/** Get Carryover Days Used.
		@return The amount of carryover days this vacation uses
	  */
	public BigDecimal getSBVM_CarryoverUsed()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SBVM_CarryoverUsed);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Vacation.
		@param SBVM_Vacation_ID A requested or approved vacation
	*/
	public void setSBVM_Vacation_ID (int SBVM_Vacation_ID)
	{
		if (SBVM_Vacation_ID < 1)
			set_ValueNoCheck (COLUMNNAME_SBVM_Vacation_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_SBVM_Vacation_ID, Integer.valueOf(SBVM_Vacation_ID));
	}

	/** Get Vacation.
		@return A requested or approved vacation
	  */
	public int getSBVM_Vacation_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SBVM_Vacation_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set SBVM_Vacation_UU.
		@param SBVM_Vacation_UU SBVM_Vacation_UU
	*/
	public void setSBVM_Vacation_UU (String SBVM_Vacation_UU)
	{
		set_Value (COLUMNNAME_SBVM_Vacation_UU, SBVM_Vacation_UU);
	}

	/** Get SBVM_Vacation_UU.
		@return SBVM_Vacation_UU	  */
	public String getSBVM_Vacation_UU()
	{
		return (String)get_Value(COLUMNNAME_SBVM_Vacation_UU);
	}

	/** Set Start Date.
		@param StartDate First effective day (inclusive)
	*/
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}