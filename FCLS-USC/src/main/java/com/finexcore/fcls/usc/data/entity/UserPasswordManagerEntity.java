//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserPasswordManagerEntity					  //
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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_PASSWORD_MANAGER")
public class UserPasswordManagerEntity implements Serializable, GenericEntity<UserPasswordManagerEntity> {

	private static final long serialVersionUID = 4998736138196984156L;

	@Id
	@Column(name = "UPM_RID_PASSWORD_MANAGER", length = 25)
	private String passwordManagerRid;

	@JoinColumn(name = "UPM_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	private UsersEntity userRid;

	@Column(name = "UPM_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "UPM_TXT_CURRENT_PASSWORD", length = 1024)
	private String currentPassword;

	@Column(name = "UPM_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "UPM_DTE_CHANGE")
	private LocalDateTime dateChange;

	@Column(name = "UPM_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UPM_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UPM_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UPM_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UPM_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UPM_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "UPM_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UPM_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UPM_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UPM_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserPasswordManagerEntity source) {

		this.userRid = source.getUserRid();
		this.configurationRid = source.getConfigurationRid();
		this.currentPassword = source.getCurrentPassword();
		this.isActive = source.getIsActive();
		this.dateChange = source.getDateChange();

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

	@JsonIgnore
	@Override
	public String getId() {
		return this.getPasswordManagerRid();
	}

	@Override
	public UserPasswordManagerEntity createNewInstance() {
		UserPasswordManagerEntity newInstance = new UserPasswordManagerEntity();
		String rid = UniqueIDGenerator.generateID("001", "UPM");
		newInstance.setPasswordManagerRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
