//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserRole									  //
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
import org.hibernate.annotations.UpdateTimestamp;

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_ROLES")
public class UserRole implements Serializable, GenericEntity<UserRole> {

	private static final long serialVersionUID = 7765126939137803324L;

	@Transient
	private String busObjectCode = "URO";

	@Id
	@Column(name = "URO_RID_USER_ROLE", length = 25)
	private String userRoleRid;

	@Column(name = "URO_RID_CONFIGURATION", length = 25)
	private String ridConfiguration;

	@Column(name = "URO_CDE_ROLR_ID", length = 36)
	private String userRoleId;

	@Column(name = "URO_NME_ROLE", length = 256)
	private String userRoleName;

	@Column(name = "URO_DSC_ROLE", length = 1024)
	private String userRoleDescription;

	@Column(name = "URO_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "URO_NUM_ROLE_GRADE", length = 2)
	private int userRoleGrade;

	@Column(name = "URO_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "URO_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "URO_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "URO_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "URO_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "URO_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "URO_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "URO_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "URO_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "URO_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "URO_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "URO_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserRole source) {
		this.ridConfiguration = source.getRidConfiguration();
		this.userRoleId = source.getUserRoleId();
		this.userRoleName = source.getUserRoleName();
		this.userRoleDescription = source.getUserRoleDescription();
		this.isActive = source.getIsActive();
		this.userRoleGrade = source.getUserRoleGrade();

		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();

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
		return this.getUserRoleRid();
	}

	@Override
	public UserRole createNewInstance() {
		UserRole newInstance = new UserRole();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserRoleRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
