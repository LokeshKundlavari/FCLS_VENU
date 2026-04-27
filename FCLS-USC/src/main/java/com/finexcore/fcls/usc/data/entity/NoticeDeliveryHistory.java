//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : NoticeDeliveryHistory				          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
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
@Table(name = "TLS_NOTICE_DELIVERY_HISTORY")
public class NoticeDeliveryHistory implements Serializable, GenericEntity<NoticeDeliveryHistory> {

	private static final long serialVersionUID = 366109679189314626L;

	@Transient
	private String busObjectCode = "NDH";

	@Id
	@Column(name = "NDH_RID_NOTICE_DELIVERY_HISTORY", length = 25)
	private String noticeDeliveryHistoryRid;

	@Column(name = "NDH_RID_EMAIL_TEMPLATE", length = 25)
	private String emailTemplateRid;

	@Column(name = "NDH_RID_NOTICE_DETAIL", length = 25)
	private String noticeDetailRid;

	@Column(name = "NDH_CDE_DELIVERY_METHOD", length = 10)
	private String deliveryType;

	@Column(name = "NDH_TXT_FROM_EMAIL_ID", length = 256)
	private String fromEmailId;

	@Column(name = "NDH_TXT_TO_EMAIL_IDS", length = 256)
	private String toEmailIds; // Keep comma seperated if multipel email ids exists

	@Column(name = "NDH_TXT_CC_EMAIL_IDS", length = 1024)
	private String ccEmailIds; // Keep comma seperated if multipel email ids exists
	
	@Column(name = "NDH_TXT_BCC_EMAIL_IDS", length = 1024)
	private String bccEmailIds; // Keep comma seperated if multipel email ids exists

	@Column(name = "NDH_IND_ATTACHMENT", length = 1)
	private String attachment;
	
	@Column(name = "NDH_NME_ATTACHMENT", length = 100)
	private String attachmentName;
	
	@Column(name = "NDH_IND_CONSOLIDATE", length = 1)
	private String isConsolidatedMail;

	@Column(name = "NDH_IND_PASSWORD", length = 1)
	private String isPasswordProtected;

	@Column(name = "NDH_TXT_PASSWORD", length = 256)
	private String attachmentPassword;

	@Column(name = "NDH_CDE_SENT_STATUS", length = 10)
	private String status;

	@Column(name = "NDH_TSP_SENT_TIMESTAMP")
	private LocalDateTime sentTimeStamp;

	@Column(name = "NDH_RID_SENT_BY_USER", length = 25)
	private String sentUserRid;

	@Lob
	@Column(name = "NDH_TXT_DELIVERY_ERROR")
	private String error;
	
	@Column(name = "NDH_CDE_EMAIL_TYPE", length = 10)
	private String emailType;
	
	@Column(name = "NDH_RID_EVENT_HEADER", length = 25)
	private String eventHeaderRid;

	@Column(name = "NDH_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "NDH_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "NDH_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "NDH_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "NDH_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "NDH_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "NDH_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "NDH_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "NDH_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "NDH_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(NoticeDeliveryHistory source) {

		this.emailTemplateRid = source.getEmailTemplateRid();
		this.noticeDetailRid = source.getNoticeDetailRid();
		this.deliveryType = source.getDeliveryType();
		this.fromEmailId = source.getFromEmailId();
		this.toEmailIds = source.getToEmailIds();
		this.ccEmailIds = source.getCcEmailIds();
		this.bccEmailIds=source.getBccEmailIds();
		this.attachment = source.getAttachment();
		this.isPasswordProtected = source.getIsPasswordProtected();
		this.attachmentPassword = source.getAttachmentPassword();
		this.status = source.getStatus();
		this.sentTimeStamp = source.getSentTimeStamp();
		this.sentUserRid = source.getSentUserRid();
		this.error = source.getError();
		this.emailType=source.getEmailType();
		this.eventHeaderRid=source.getEventHeaderRid();
		
		this.attachmentName=source.getAttachmentName();
		this.isConsolidatedMail=source.getIsConsolidatedMail();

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
		return this.getNoticeDeliveryHistoryRid();
	}

	@Override
	public NoticeDeliveryHistory createNewInstance() {
		NoticeDeliveryHistory newInstance = new NoticeDeliveryHistory();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setNoticeDeliveryHistoryRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
