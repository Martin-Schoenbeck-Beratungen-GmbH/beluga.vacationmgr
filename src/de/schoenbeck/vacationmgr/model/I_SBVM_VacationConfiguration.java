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
package de.schoenbeck.vacationmgr.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for SBVM_VacationConfiguration
 *  @author iDempiere (generated) 
 *  @version Release 13
 */
@SuppressWarnings("all")
public interface I_SBVM_VacationConfiguration 
{

    /** TableName=SBVM_VacationConfiguration */
    public static final String Table_Name = "SBVM_VacationConfiguration";

    /** AD_Table_ID=1000017 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsDefault */
    public static final String COLUMNNAME_IsDefault = "IsDefault";

	/** Set Default.
	  * Default value
	  */
	public void setIsDefault (boolean IsDefault);

	/** Get Default.
	  * Default value
	  */
	public boolean isDefault();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name SBVM_CarryoverTime */
    public static final String COLUMNNAME_SBVM_CarryoverTime = "SBVM_CarryoverTime";

	/** Set Vacation Carryover Time.
	  * The time within the next year, where this year&#039;
s vacation days can still be used.
	  */
	public void setSBVM_CarryoverTime (BigDecimal SBVM_CarryoverTime);

	/** Get Vacation Carryover Time.
	  * The time within the next year, where this year&#039;
s vacation days can still be used.
	  */
	public BigDecimal getSBVM_CarryoverTime();

    /** Column name SBVM_TotalDays */
    public static final String COLUMNNAME_SBVM_TotalDays = "SBVM_TotalDays";

	/** Set Vacation Days in Year	  */
	public void setSBVM_TotalDays (BigDecimal SBVM_TotalDays);

	/** Get Vacation Days in Year	  */
	public BigDecimal getSBVM_TotalDays();

    /** Column name SBVM_VacationConfiguration_ID */
    public static final String COLUMNNAME_SBVM_VacationConfiguration_ID = "SBVM_VacationConfiguration_ID";

	/** Set Vacation Configuration	  */
	public void setSBVM_VacationConfiguration_ID (int SBVM_VacationConfiguration_ID);

	/** Get Vacation Configuration	  */
	public int getSBVM_VacationConfiguration_ID();

    /** Column name SBVM_VacationConfiguration_UU */
    public static final String COLUMNNAME_SBVM_VacationConfiguration_UU = "SBVM_VacationConfiguration_UU";

	/** Set SBVM_VacationConfiguration_UU	  */
	public void setSBVM_VacationConfiguration_UU (String SBVM_VacationConfiguration_UU);

	/** Get SBVM_VacationConfiguration_UU	  */
	public String getSBVM_VacationConfiguration_UU();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
}
