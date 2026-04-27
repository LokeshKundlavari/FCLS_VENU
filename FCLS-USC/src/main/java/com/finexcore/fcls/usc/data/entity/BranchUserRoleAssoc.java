//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BranchUserRoleAssoc	                      //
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

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_BRANCH_USER_ROLE_ASSOC")
public class BranchUserRoleAssoc implements Serializable, GenericEntity<BranchUserRoleAssoc> {

	private static final long serialVersionUID = 8411610559788074702L;

	@Transient
	private String busObjectCode = "BRA";

	@Id
	@Column(name = "BRA_RID_BRACH_USER_ROLE_ASSOC", length = 25)
	private String branchUserRoleRid;

	@Column(name = "BRA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "BRA_RID_BRANCH")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Branch.class)
	private Branch branchRid;

	@JoinColumn(name = "BRA_RID_USER_ROLE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UserRole.class)
	private UserRole userRoleRid;

	@Column(name = "BRA_IND_MAIN_ROLE", length = 1)
	private String isMainUserRole;

//	@Column(name = "BRA_IND_SECOND_ROLE", length = 1)
//	private String isSecondUserRole;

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
	public void update(BranchUserRoleAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.branchRid = source.getBranchRid();
		this.userRoleRid = source.getUserRoleRid();
		this.isMainUserRole=source.getIsMainUserRole();
//		this.isSecondUserRole=source.getIsSecondUserRole();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP=source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getBranchUserRoleRid();
	}

	@Override
	public BranchUserRoleAssoc createNewInstance() {
		BranchUserRoleAssoc newInstance = new BranchUserRoleAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setBranchUserRoleRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
