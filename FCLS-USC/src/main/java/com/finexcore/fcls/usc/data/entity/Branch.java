//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Branch				                      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 28 Dec 2023                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  // 
//                                                                                    //  
//************************************************************************************//

package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_BRANCHES")
public class Branch implements Serializable, GenericEntity<Branch> {

	private static final long serialVersionUID = 6419967761300373992L;

	@Transient
	private String busObjectCode = "BRA";

	@Id
	@Column(name = "BRA_RID_BRANCH", length = 25)
	private String branchRid;

	@Column(name = "BRA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "BRA_RID_TIME_REGION")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = TimeRegion.class)
	private TimeRegion timeRegionRid;

	@Column(name = "BRA_RID_BANK", length = 25)
	private String bankRid;

	@Column(name = "BRA_CDE_BRANCH", length = 10)
	private String branchCode;

	@Column(name = "BRA_NME_BRANCH", length = 256)
	private String branchName;

	@Column(name = "BRA_DSC_BRANCH", length = 1024)
	private String branchDescription;

	@Column(name = "BRA_IND_MAIN_BRANCH", length = 1)
	private String isMainBranch;

	@Column(name = "BRA_IND_TRAN_BRANCH", length = 1)
	private String isTransactionalBranch;

	@Column(name = "BRA_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "BRA_CDE_BRANCH_ENTITY_CODE", length = 10)
	private String branchEntityCode;

	@Column(name = "BRA_CDE_BRANCH_COUNTRY", length = 2)
	private String branchCountry;

	@Column(name = "BRA_CDE_BRANCH_LOCATION", length = 3)
	private String branchLocation;

	@Column(name = "BRA_CDE_BRANCH_LOCAL_CCY", length = 3)
	private String branchLocalCurrency;

	@Column(name = "BRA_CDE_BRANCH_FUNCTIONAL_CCY", length = 3)
	private String branchFunctionalCurrency;

	@Column(name = "BRA_CDE_BRANCH_CALENDAR", length = 10)
	private String branchCalendar;

	@Column(name = "BRA_CDE_BRANCH_FISCAL_YEAR", length = 5)
	private String branchFiscalYear;

	@Column(name = "BRA_CDE_BRANCH_GRACE_PERIOD", length = 5)
	private String branchGracePeriod;

	@Column(name = "BRA_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "BRA_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "BRA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "BRA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "BRA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "BRA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "BRA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "BRA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "BRA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "BRA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "BRA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "BRA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Branch source) {
		this.configurationRid = source.getConfigurationRid();
		this.timeRegionRid = source.getTimeRegionRid();
		this.bankRid = source.getBankRid();
		this.branchCode = source.getBranchCode();
		this.branchName = source.getBranchName();
		this.branchDescription = source.getBranchDescription();
		this.isMainBranch = source.getIsMainBranch();
		this.isTransactionalBranch = source.getIsTransactionalBranch();
		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();
		this.isActive = source.getIsActive();
		this.branchEntityCode = source.getBranchEntityCode();
		this.branchCountry = source.getBranchCountry();
		this.branchLocation = source.getBranchLocation();
		this.branchLocalCurrency = source.getBranchLocalCurrency();
		this.branchFunctionalCurrency = source.getBranchFunctionalCurrency();
		this.branchCalendar = source.getBranchCalendar();
		this.branchFiscalYear = source.getBranchFiscalYear();
		this.branchGracePeriod = source.getBranchGracePeriod();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getBranchRid();
	}

	@Override
	public Branch createNewInstance() {
		Branch newInstance = new Branch();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setBranchRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
