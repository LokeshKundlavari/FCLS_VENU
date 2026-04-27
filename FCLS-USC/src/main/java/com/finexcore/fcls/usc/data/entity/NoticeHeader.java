//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : NoticeHeader						          //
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
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_NOTICE_HEADER")
public class NoticeHeader implements Serializable, GenericEntity<NoticeHeader> {

	private static final long serialVersionUID = 6200074684044845971L;

	@Transient
	private String busObjectCode = "NOH";

	@Id
	@Column(name = "NOH_RID_NOTICE_HEADER", length = 25)
	private String noticeHeaderRid;

	@Column(name = "NOH_RID_TEMPLATE", length = 25)
	private String noticeTemplateRid;

	@Column(name = "NOH_RID_EVENT_HEADER", length = 25)
	private String eventHeaderRid;

	@Column(name = "NOH_RID_WORKFLOW_STEP", length = 25)
	private String workflowStepRid;

	@Column(name = "NOH_CDE_NOTICE_STATUS", length = 10)
	private String status;									// DRAFT , SENT

	@Column(name = "NOH_TXT_TO_EMAIL_IDS", length = 1024)
	private String toEmailIds;

	@Column(name = "NOH_TXT_CC_EMAIL_IDS", length = 1024)
	private String ccEmailIds;

	@Column(name = "NOH_TXT_BCC_EMAIL_IDS", length = 1024)
	private String bccEmailIds;
	
	@Column(name = "NOH_TXT_LOAN_RIDS", length = 1024)
	private String maturityFacilityLoanRids;
	
	@Column(name = "NOH_TXT_FAX_NUM_IDS", length = 1024)
	private String faxIds;

	@Column(name = "NOH_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "NOH_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "NOH_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "NOH_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "NOH_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "NOH_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "NOH_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "NOH_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "NOH_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "NOH_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(NoticeHeader source) {

		this.noticeTemplateRid = source.getNoticeTemplateRid();
		this.eventHeaderRid = source.getEventHeaderRid();
		this.workflowStepRid = source.getWorkflowStepRid();
		this.status = source.getStatus();

		this.toEmailIds = source.getToEmailIds();
		this.ccEmailIds = source.getCcEmailIds();
		this.bccEmailIds = source.getBccEmailIds();
		
		this.maturityFacilityLoanRids=source.getMaturityFacilityLoanRids();
		this.faxIds=source.getFaxIds();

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
		return this.getNoticeHeaderRid();
	}

	@Override
	public NoticeHeader createNewInstance() {
		NoticeHeader newInstance = new NoticeHeader();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setNoticeHeaderRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
