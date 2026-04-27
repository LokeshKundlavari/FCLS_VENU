//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserOTPEntity							 	  //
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

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_OTP")
public class UserOTPEntity implements GenericEntity<UserOTPEntity> {

	@Id
	@Column(name = "USO_RID_OTP", length = 25)
	private String otpRid;

	@Column(name = "USO_RID_LOGON", length = 25)
	private String logonRid;

	@Column(name = "USO_RID_USER", length = 25)
	private String userRid;

	@Column(name = "USO_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "USO_CDE_OTP", length = 10)
	private String otpCode;

	@Column(name = "USO_TSP_OTP_CREATION")
	@CreationTimestamp
	private LocalDateTime optCreationTime;

	@Column(name = "USO_TSP_OTP_EXPIRY")
	private LocalDateTime optExpiryTime;

	@Column(name = "USO_CDE_OTP_VALIDATION_STATUS", length = 5)
	private String optValidationStatus;

	@Column(name = "USO_INT_OTP_STATUS", length = 1)
	private String otpStatus;

	@Column(name = "USO_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USO_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USO_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USO_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USO_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USO_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "USO_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USO_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USO_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USO_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserOTPEntity source) {

		this.logonRid = source.getLogonRid();
		this.userRid = source.getUserRid();
		this.configurationRid = source.getConfigurationRid();
		this.otpCode = source.getOtpCode();
		this.optCreationTime = source.getOptCreationTime();
		this.optExpiryTime = source.getOptExpiryTime();
		this.optValidationStatus = source.getOptValidationStatus();
		this.otpStatus = source.getOtpStatus();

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
		return this.getOtpRid();
	}

	@Override
	public UserOTPEntity createNewInstance() {
		UserOTPEntity newInstance = new UserOTPEntity();
		String rid = UniqueIDGenerator.generateID("001", "USO");
		newInstance.setOtpRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
