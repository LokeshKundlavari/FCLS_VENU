//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SuperAdminSetting						      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 01 Jan 2024                                 //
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
@Table(name = "TLS_SUPER_ADMIN_SETTINGS")
public class SuperAdminSetting implements Serializable, GenericEntity<SuperAdminSetting> {

	private static final long serialVersionUID = 8862830887126692543L;

	@Transient
	private String busObjectCode = "SAS";

	@Id
	@Column(name = "SAS_RID_SUPER_ADMIN_SETTING", length = 25)
	private String superAdminSettingRid;

	@Column(name = "SAS_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "SAS_NUM_SESSION_TIMEOUT", length = 5)
	private int sessionTimeout;

	@Column(name = "SAS_IND_PASSWORD_POLICY_EXCEMPTION", length = 1)
	private String passwordPolicyExcemption;

	@Column(name = "SAS_IND_USER_SETTING_EXCEMPTION", length = 1)
	private String userSettingExcemption;
	
	@Column(name = "SAS_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "SAS_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SAS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SAS_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SAS_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SAS_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SAS_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "SAS_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SAS_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SAS_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SAS_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(SuperAdminSetting source) {

		this.configurationRid = source.getConfigurationRid();
		this.sessionTimeout = source.getSessionTimeout();
		this.passwordPolicyExcemption = source.getPasswordPolicyExcemption();
		this.userSettingExcemption = source.getUserSettingExcemption();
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
		return this.getSuperAdminSettingRid();
	}

	@Override
	public SuperAdminSetting createNewInstance() {
		SuperAdminSetting newInstance = new SuperAdminSetting();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setSuperAdminSettingRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
