//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : LoginSupportRequest				          //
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

@Data
@Entity
@Table(name = "TLS_LOGIN_SUPPORT_REQUESTS")
public class LoginSupportRequest implements Serializable, GenericEntity<LoginSupportRequest> {

	private static final long serialVersionUID = -748807762356178192L;

	@Transient
	private String busObjectCode = "LSR";

	@Id
	@Column(name = "LSR_RID_LOGIN_SUPPORT", length = 25)
	private String loginSupportRequestRid;

	@Column(name = "LSR_UID_USER_ID", length = 36)
	private String userId;

	@Column(name = "LSR_TXT_EMAIL_ID", length = 100)
	private String userEmailId;

	@Column(name = "LSR_CDE_ISSUE_CATEGORY", length = 50)
	private String issueCategory;

	@Column(name = "LSR_DSC_ISSUE_DESCRIPTION", length = 1024)
	private String issueDescription;

	@Column(name = "LSR_TSP_EMAIL_SENT")
	private LocalDateTime emailSentDate;

	@Column(name = "LSR_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "LSR_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "LSR_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "LSR_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "LSR_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "LSR_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "LSR_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "LSR_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "LSR_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "LSR_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(LoginSupportRequest source) {

		this.userId = source.getUserId();
		this.userEmailId = source.getUserEmailId();
		this.issueCategory = source.getIssueCategory();
		this.issueDescription = source.getIssueDescription();
		this.emailSentDate = source.getEmailSentDate();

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
		return this.getLoginSupportRequestRid();
	}

	@Override
	public LoginSupportRequest createNewInstance() {
		LoginSupportRequest newInstance = new LoginSupportRequest();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setLoginSupportRequestRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
