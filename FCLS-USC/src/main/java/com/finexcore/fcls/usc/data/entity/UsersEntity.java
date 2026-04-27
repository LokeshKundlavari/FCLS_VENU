//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UsersEntity								  //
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
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USERS")
public class UsersEntity implements Serializable, GenericEntity<UsersEntity> {

	private static final long serialVersionUID = 4998736138196984156L;

	@Id
	@Column(name = "USE_RID_USER", length = 25)
	private String userRid;

	@Column(name = "USE_RID_CONFIGURATION", length = 25)
	private String ridConfiguration;

	@Column(name = "USE_CDE_USER_ID", length = 36)
	private String userId;

	@Column(name = "USE_TXT_EMAIL_ID", length = 100)
	private String userEmail;

	@Column(name = "USE_CDE_USER_PREFIX", length = 10)
	private String userPrefix;

	@Column(name = "USE_NME_FIRST_NAME", length = 50)
	private String userFirstName;

	@Column(name = "USE_NME_MIDDLE_NAME", length = 50)
	private String userMiddleName;

	@Column(name = "USE_NME_LAST_NAME", length = 50)
	private String userLastName;

	@Column(name = "USE_DSC_USER", length = 1024)
	private String userDescription;

	@Column(name = "USE_CDE_COUNTRY", length = 2)
	private String userCountry;

	@Column(name = "USE_CDE_LOCATION", length = 3)
	private String userLocation;

	@Column(name = "USE_CDE_LANGUAGE", length = 3)
	private String userLanguage;

	@Column(name = "USE_RID_TITLE")
	private String ridTitle;

	@Column(name = "USE_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "USE_IND_UI_USER", length = 1)
	private String isUiUser;

	@Column(name = "USE_RID_MANAGER", length = 25)
	private String ridManager;

	@Column(name = "USE_IND_FORCE_PASS_CHANGE", length = 1)
	private String forcePassChange;

	@Column(name = "USE_IND_EXTERNAL_USER", length = 1)
	private String isExternalUser;

	@Column(name = "USE_DTE_USER_EXPIRY_DATE")
	private LocalDateTime userExpiryDate;

	@Column(name = "USE_TXT_USER_CONTACT1", length = 20)
	private String contanctNumber1;

	@Column(name = "USE_TXT_USER_CONTACT2", length = 20)
	private String contanctNumber2;

	@Column(name = "USE_IND_LOCKED", length = 1)
	private String isUserLocked;

	@Column(name = "USE_NUM_FAILED_ATTEMPTS")
	private Integer userFailedAttempts;

	@Column(name = "USE_CDE_MAIN_STATUS")
	private String mainStatus;

	@Column(name = "USE_CDE_SUB_STATUS")
	private String subStatus;

	@Column(name = "USE_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USE_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USE_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USE_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USE_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USE_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "USE_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USE_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USE_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USE_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UsersEntity source) {

		this.ridConfiguration = source.getRidConfiguration();
		this.userId = source.getUserId();
		this.userPrefix = source.getUserPrefix();
		this.userFirstName = source.getUserFirstName();
		this.userLastName = source.getUserLastName();
		this.userMiddleName = source.getUserMiddleName();
		this.userDescription = source.getUserDescription();
		this.userEmail = source.getUserEmail();
		this.userCountry = source.getUserCountry();
		this.userLocation = source.getUserLocation();
		this.userLanguage = source.getUserLanguage();

		this.ridTitle = source.getRidTitle();
		this.isActive = source.getIsActive();
		this.isUiUser = source.getIsUiUser();
		this.ridManager = source.getRidManager();
		this.forcePassChange = source.getForcePassChange();
		this.isExternalUser = source.getIsExternalUser();
		this.userExpiryDate = source.getUserExpiryDate();

		this.contanctNumber1 = source.getContanctNumber1();
		this.contanctNumber2 = source.getContanctNumber2();
		this.userFailedAttempts = source.getUserFailedAttempts();
		this.isUserLocked = source.getIsUserLocked();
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
		return this.getUserRid();
	}

	@Override
	public UsersEntity createNewInstance() {
		UsersEntity newInstance = new UsersEntity();
		String rid = UniqueIDGenerator.generateID("001", "USE");
		newInstance.setUserRid(rid);
		newInstance.update(this);
		return newInstance;
	}

	@Transient
	private String token;
}
