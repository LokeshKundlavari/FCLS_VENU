//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : EmailTemplate						          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Nandini Vaddevalli                          //
//     Written on                       : 18 June 2024                                //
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
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_EMAIL_TEMPLATE")
public class EmailTemplate implements Serializable, GenericEntity<EmailTemplate> {

	private static final long serialVersionUID = 8855150453836113514L;

	@Transient
	private String busObjectCode = "EMT";

	@Id
	@Column(name = "EMT_RID_EMAIL_TEMPLATE", length = 25)
	private String emailTemplateRid;

	@Column(name = "EMT_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "EMT_RID_NOTICE_TYPE", length = 25)
	private String noticeTypeRid;

	@Column(name = "EMT_TXT_SUBJECT", length = 256)
	private String subject;

	@Column(name = "EMT_TXT_GREETING", length = 1024)
	private String greetings;

	@Lob
	@Column(name = "EMT_TXT_BODY")
	private String body;

	@Column(name = "EMT_TXT_SIGNATURE", length = 1024)
	private String signature;

	@Lob
	@Column(name = "EMT_TXT_DISCLAIMER")
	private String disclaimer;

	@Column(name = "EMT_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "EMT_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "EMT_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "EMT_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "EMT_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "EMT_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "EMT_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "EMT_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "EMT_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "EMT_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "EMT_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(EmailTemplate source) {

		this.configurationRid = source.getConfigurationRid();
		this.noticeTypeRid = source.getNoticeTypeRid();
		this.subject = source.getSubject();
		this.greetings = source.getGreetings();
		this.body = source.getBody();
		this.signature = source.getSignature();
		this.disclaimer = source.getDisclaimer();
		this.isActive = source.getIsActive();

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
		return this.getEmailTemplateRid();
	}

	@Override
	public EmailTemplate createNewInstance() {
		EmailTemplate newInstance = new EmailTemplate();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setEmailTemplateRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
