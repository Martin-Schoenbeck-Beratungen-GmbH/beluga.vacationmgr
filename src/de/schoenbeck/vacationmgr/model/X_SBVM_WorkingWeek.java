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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for SBVM_WorkingWeek
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="SBVM_WorkingWeek")
public class X_SBVM_WorkingWeek extends PO implements I_SBVM_WorkingWeek, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260821L;

    /** Standard Constructor */
    public X_SBVM_WorkingWeek (Properties ctx, int SBVM_WorkingWeek_ID, String trxName)
    {
      super (ctx, SBVM_WorkingWeek_ID, trxName);
      /** if (SBVM_WorkingWeek_ID == 0)
        {
			setName (null);
			setOnFriday (true);
// Y
			setOnMonday (true);
// Y
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (true);
// Y
			setOnTuesday (true);
// Y
			setOnWednesday (true);
// Y
			setSBVM_WorkingWeek_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_WorkingWeek (Properties ctx, int SBVM_WorkingWeek_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_WorkingWeek_ID, trxName, virtualColumns);
      /** if (SBVM_WorkingWeek_ID == 0)
        {
			setName (null);
			setOnFriday (true);
// Y
			setOnMonday (true);
// Y
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (true);
// Y
			setOnTuesday (true);
// Y
			setOnWednesday (true);
// Y
			setSBVM_WorkingWeek_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_WorkingWeek (Properties ctx, String SBVM_WorkingWeek_UU, String trxName)
    {
      super (ctx, SBVM_WorkingWeek_UU, trxName);
      /** if (SBVM_WorkingWeek_UU == null)
        {
			setName (null);
			setOnFriday (true);
// Y
			setOnMonday (true);
// Y
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (true);
// Y
			setOnTuesday (true);
// Y
			setOnWednesday (true);
// Y
			setSBVM_WorkingWeek_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_WorkingWeek (Properties ctx, String SBVM_WorkingWeek_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_WorkingWeek_UU, trxName, virtualColumns);
      /** if (SBVM_WorkingWeek_UU == null)
        {
			setName (null);
			setOnFriday (true);
// Y
			setOnMonday (true);
// Y
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (true);
// Y
			setOnTuesday (true);
// Y
			setOnWednesday (true);
// Y
			setSBVM_WorkingWeek_ID (0);
        } */
    }

    /** Load Constructor */
    public X_SBVM_WorkingWeek (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_SBVM_WorkingWeek[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set Name.
		@param Name Alphanumeric identifier of the entity
	*/
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName()
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Set Friday.
		@param OnFriday Available on Fridays
	*/
	public void setOnFriday (boolean OnFriday)
	{
		set_Value (COLUMNNAME_OnFriday, Boolean.valueOf(OnFriday));
	}

	/** Get Friday.
		@return Available on Fridays
	  */
	public boolean isOnFriday()
	{
		Object oo = get_Value(COLUMNNAME_OnFriday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Monday.
		@param OnMonday Available on Mondays
	*/
	public void setOnMonday (boolean OnMonday)
	{
		set_Value (COLUMNNAME_OnMonday, Boolean.valueOf(OnMonday));
	}

	/** Get Monday.
		@return Available on Mondays
	  */
	public boolean isOnMonday()
	{
		Object oo = get_Value(COLUMNNAME_OnMonday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Saturday.
		@param OnSaturday Available on Saturday
	*/
	public void setOnSaturday (boolean OnSaturday)
	{
		set_Value (COLUMNNAME_OnSaturday, Boolean.valueOf(OnSaturday));
	}

	/** Get Saturday.
		@return Available on Saturday
	  */
	public boolean isOnSaturday()
	{
		Object oo = get_Value(COLUMNNAME_OnSaturday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Sunday.
		@param OnSunday Available on Sundays
	*/
	public void setOnSunday (boolean OnSunday)
	{
		set_Value (COLUMNNAME_OnSunday, Boolean.valueOf(OnSunday));
	}

	/** Get Sunday.
		@return Available on Sundays
	  */
	public boolean isOnSunday()
	{
		Object oo = get_Value(COLUMNNAME_OnSunday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Thursday.
		@param OnThursday Available on Thursdays
	*/
	public void setOnThursday (boolean OnThursday)
	{
		set_Value (COLUMNNAME_OnThursday, Boolean.valueOf(OnThursday));
	}

	/** Get Thursday.
		@return Available on Thursdays
	  */
	public boolean isOnThursday()
	{
		Object oo = get_Value(COLUMNNAME_OnThursday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Tuesday.
		@param OnTuesday Available on Tuesdays
	*/
	public void setOnTuesday (boolean OnTuesday)
	{
		set_Value (COLUMNNAME_OnTuesday, Boolean.valueOf(OnTuesday));
	}

	/** Get Tuesday.
		@return Available on Tuesdays
	  */
	public boolean isOnTuesday()
	{
		Object oo = get_Value(COLUMNNAME_OnTuesday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Wednesday.
		@param OnWednesday Available on Wednesdays
	*/
	public void setOnWednesday (boolean OnWednesday)
	{
		set_Value (COLUMNNAME_OnWednesday, Boolean.valueOf(OnWednesday));
	}

	/** Get Wednesday.
		@return Available on Wednesdays
	  */
	public boolean isOnWednesday()
	{
		Object oo = get_Value(COLUMNNAME_OnWednesday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Working Week.
		@param SBVM_WorkingWeek_ID A list of days designating work days
	*/
	public void setSBVM_WorkingWeek_ID (int SBVM_WorkingWeek_ID)
	{
		if (SBVM_WorkingWeek_ID < 1)
			set_ValueNoCheck (COLUMNNAME_SBVM_WorkingWeek_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_SBVM_WorkingWeek_ID, Integer.valueOf(SBVM_WorkingWeek_ID));
	}

	/** Get Working Week.
		@return A list of days designating work days
	  */
	public int getSBVM_WorkingWeek_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SBVM_WorkingWeek_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set SBVM_WorkingWeek_UU.
		@param SBVM_WorkingWeek_UU SBVM_WorkingWeek_UU
	*/
	public void setSBVM_WorkingWeek_UU (String SBVM_WorkingWeek_UU)
	{
		set_Value (COLUMNNAME_SBVM_WorkingWeek_UU, SBVM_WorkingWeek_UU);
	}

	/** Get SBVM_WorkingWeek_UU.
		@return SBVM_WorkingWeek_UU	  */
	public String getSBVM_WorkingWeek_UU()
	{
		return (String)get_Value(COLUMNNAME_SBVM_WorkingWeek_UU);
	}
}