//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserBranchAssoc							  //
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
@Table(name = "TLS_USER_BRANCH_ASSOC")
public class UserBranchAssoc implements Serializable, GenericEntity<UserBranchAssoc> {

	private static final long serialVersionUID = -6616628986396630129L;

	@Transient
	private String busObjectCode = "UBA";

	@Id
	@Column(name = "UBA_RID_USER_BRANCH", length = 25)
	private String userBranchRid;

	@Column(name = "UBA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@JoinColumn(name = "UBA_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@JoinColumn(name = "UBA_RID_BRANCH")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Branch.class)
	private Branch branchRid;

	@Column(name = "UBA_IND_MAIN_BRANCH", length = 1)
	private String isMainBranch;

//	@Column(name = "UBA_IND_BEHALF_BRANCH", length = 1)
//	private String isBehalfOfBranch="N";

	@Column(name = "UBA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UBA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UBA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UBA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UBA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UBA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "UBA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UBA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UBA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UBA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserBranchAssoc source) {

		this.configurationRid = source.getConfigurationRid();
		this.userRid = source.getUserRid();
		this.branchRid = source.getBranchRid();
		this.isMainBranch = source.getIsMainBranch();
//		this.isBehalfOfBranch = source.getIsBehalfOfBranch();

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
		return this.getUserBranchRid();
	}

	@Override
	public UserBranchAssoc createNewInstance() {
		UserBranchAssoc newInstance = new UserBranchAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserBranchRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
