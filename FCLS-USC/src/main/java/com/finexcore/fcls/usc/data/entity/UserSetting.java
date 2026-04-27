//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserSetting							      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 May 2024                                 //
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

@Data
@Entity
@Table(name = "TLS_USER_SETTINGS")
public class UserSetting implements Serializable, GenericEntity<UserSetting> {

	private static final long serialVersionUID = -6450033217895274293L;

	@Transient
	private String busObjectCode = "USS";

	@Id
	@Column(name = "USS_RID_USER_SETTING", length = 25)
	private String userSettingRid;

	@Column(name = "USS_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "USS_NUM_SESSION_TIMEOUT", length = 5)
	private int sessionTimeOut;

	@Column(name = "USS_NUM_SUSPEND_WARNING_TIME", length = 5)
	private int suspendWarningTime;

	@Column(name = "USS_NUM_CLOSING_WARNING_TIME", length = 5)
	private int closingWarningTime;
	
	@Column(name = "USS_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "USS_NUM_FAILED_LOGIN", length = 5)
	private int failedLoginAttempts;

	@Column(name = "USS_NUM_CONCURRENT_USERS", length = 5)
	private int concurrentUsers;

	@Column(name = "USS_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USS_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USS_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USS_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USS_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "USS_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USS_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USS_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USS_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserSetting source) {

		this.configurationRid = source.getConfigurationRid();
		this.sessionTimeOut = source.getSessionTimeOut();
		this.suspendWarningTime = source.getSuspendWarningTime();
		this.closingWarningTime = source.getClosingWarningTime();
		this.failedLoginAttempts = source.getFailedLoginAttempts();
		this.concurrentUsers = source.getConcurrentUsers();
		this.isActive=source.getIsActive();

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
		return this.getUserSettingRid();
	}

	@Override
	public UserSetting createNewInstance() {
		UserSetting newInstance = new UserSetting();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserSettingRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
