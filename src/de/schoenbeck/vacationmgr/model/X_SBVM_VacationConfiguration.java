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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for SBVM_VacationConfiguration
 *  @author iDempiere (generated)
 *  @version Release 13 - $Id$ */
@org.adempiere.base.Model(table="SBVM_VacationConfiguration")
public class X_SBVM_VacationConfiguration extends PO implements I_SBVM_VacationConfiguration, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260821L;

    /** Standard Constructor */
    public X_SBVM_VacationConfiguration (Properties ctx, int SBVM_VacationConfiguration_ID, String trxName)
    {
      super (ctx, SBVM_VacationConfiguration_ID, trxName);
      /** if (SBVM_VacationConfiguration_ID == 0)
        {
			setIsDefault (false);
// N
			setName (null);
			setSBVM_VacationConfiguration_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_VacationConfiguration (Properties ctx, int SBVM_VacationConfiguration_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_VacationConfiguration_ID, trxName, virtualColumns);
      /** if (SBVM_VacationConfiguration_ID == 0)
        {
			setIsDefault (false);
// N
			setName (null);
			setSBVM_VacationConfiguration_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_VacationConfiguration (Properties ctx, String SBVM_VacationConfiguration_UU, String trxName)
    {
      super (ctx, SBVM_VacationConfiguration_UU, trxName);
      /** if (SBVM_VacationConfiguration_UU == null)
        {
			setIsDefault (false);
// N
			setName (null);
			setSBVM_VacationConfiguration_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_SBVM_VacationConfiguration (Properties ctx, String SBVM_VacationConfiguration_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, SBVM_VacationConfiguration_UU, trxName, virtualColumns);
      /** if (SBVM_VacationConfiguration_UU == null)
        {
			setIsDefault (false);
// N
			setName (null);
			setSBVM_VacationConfiguration_ID (0);
        } */
    }

    /** Load Constructor */
    public X_SBVM_VacationConfiguration (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_SBVM_VacationConfiguration[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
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

	/** Set Default.
		@param IsDefault Default value
	*/
	public void setIsDefault (boolean IsDefault)
	{
		set_Value (COLUMNNAME_IsDefault, Boolean.valueOf(IsDefault));
	}

	/** Get Default.
		@return Default value
	  */
	public boolean isDefault()
	{
		Object oo = get_Value(COLUMNNAME_IsDefault);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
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

	/** Set Vacation Carryover Time.
		@param SBVM_CarryoverTime The time within the next year, where this year&#039;s vacation days can still be used.
	*/
	public void setSBVM_CarryoverTime (BigDecimal SBVM_CarryoverTime)
	{
		set_Value (COLUMNNAME_SBVM_CarryoverTime, SBVM_CarryoverTime);
	}

	/** Get Vacation Carryover Time.
		@return The time within the next year, where this year&#039;s vacation days can still be used.
	  */
	public BigDecimal getSBVM_CarryoverTime()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SBVM_CarryoverTime);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Vacation Days in Year.
		@param SBVM_TotalDays Vacation Days in Year
	*/
	public void setSBVM_TotalDays (BigDecimal SBVM_TotalDays)
	{
		set_Value (COLUMNNAME_SBVM_TotalDays, SBVM_TotalDays);
	}

	/** Get Vacation Days in Year.
		@return Vacation Days in Year	  */
	public BigDecimal getSBVM_TotalDays()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SBVM_TotalDays);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Vacation Configuration.
		@param SBVM_VacationConfiguration_ID Vacation Configuration
	*/
	public void setSBVM_VacationConfiguration_ID (int SBVM_VacationConfiguration_ID)
	{
		if (SBVM_VacationConfiguration_ID < 1)
			set_ValueNoCheck (COLUMNNAME_SBVM_VacationConfiguration_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_SBVM_VacationConfiguration_ID, Integer.valueOf(SBVM_VacationConfiguration_ID));
	}

	/** Get Vacation Configuration.
		@return Vacation Configuration	  */
	public int getSBVM_VacationConfiguration_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SBVM_VacationConfiguration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set SBVM_VacationConfiguration_UU.
		@param SBVM_VacationConfiguration_UU SBVM_VacationConfiguration_UU
	*/
	public void setSBVM_VacationConfiguration_UU (String SBVM_VacationConfiguration_UU)
	{
		set_Value (COLUMNNAME_SBVM_VacationConfiguration_UU, SBVM_VacationConfiguration_UU);
	}

	/** Get SBVM_VacationConfiguration_UU.
		@return SBVM_VacationConfiguration_UU	  */
	public String getSBVM_VacationConfiguration_UU()
	{
		return (String)get_Value(COLUMNNAME_SBVM_VacationConfiguration_UU);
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