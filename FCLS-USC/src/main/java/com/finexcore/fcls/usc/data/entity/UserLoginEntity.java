//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserLoginEntity							  //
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
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;


@Entity
@Data
@Table(name = "TLS_USER_LOGIN")
public class UserLoginEntity implements Serializable, GenericEntity<UserLoginEntity>
{

	private static final long serialVersionUID = 4998736138196984156L;

	@Id
	@Column(name = "USL_RID_LOGON", length = 25)
	private String logonRid;
	
	@Column(name = "USL_RID_USER",length = 25)
	private String userRid;
	
	@Column(name = "USL_RID_CONFIGURATION",length=25)
	private String configurationRid;
	
	@Column(name = "USL_IND_SUCCESS_LOGIN", length = 1)
	private String successLogin;
	
	@Column(name = "USL_DTE_SUCCESS_LOGIN")
	private LocalDateTime successLoginDate;
	
	@Column(name = "USL_IND_FAILED_LOGIN", length = 1)
	private String failedLogin;
	
	@Column(name = "USL_DTE_FAILED_LOGIN")
	private LocalDateTime failedLoginDate;
	
	@Column(name = "USL_CDE_LOGIN_COUNTRY", length = 2)
	private String loginCountry;
	
	@Column(name = "USL_CDE_LOGIN_LOCATION", length = 3)
	private String loginLocation;
	
	@Column(name = "USL_TXT_LOGIN_IP", length = 16)
	private String loginIp;
	
	@Column(name = "USL_RID_REC_CREATE_USER", length = 25)
	private String createUserId;
	
	@Column(name = "USL_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;
	
	@Column(name = "USL_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;
	
	@Column(name = "USL_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;
	
	@Column(name = "USL_TXT_REC_CREATE_IP", length = 16)
	private String createIP;
	
	@Column(name = "USL_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;
	
	@Column(name = "USL_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;
	
	@Column(name = "USL_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;
	
	@Column(name = "USL_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;
	
	@Column(name = "USL_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserLoginEntity source) {
		this.logonRid = source.getLogonRid();
		this.userRid = source.getUserRid();
		this.configurationRid = source.getConfigurationRid();
		this.successLogin = source.getSuccessLogin();
		this.successLoginDate = source.getSuccessLoginDate();
		this.failedLogin = source.getFailedLogin();
		this.failedLoginDate = source.getFailedLoginDate();
		this.loginCountry = source.getLoginCountry();
		this.loginLocation = source.getLoginLocation();
		this.loginIp = source.getLoginIp();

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
	public String getId()
	{
		return this.getLogonRid();
	}

	@Override
	public UserLoginEntity createNewInstance()
	{
		UserLoginEntity newInstance = new UserLoginEntity();
		String rid = UniqueIDGenerator.generateID("001","USL");
		newInstance.setLogonRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
