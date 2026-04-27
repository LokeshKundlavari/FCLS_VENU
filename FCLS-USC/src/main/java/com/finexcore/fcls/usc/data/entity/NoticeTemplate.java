//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : NoticeTemplate					          //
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
@Table(name = "TLS_NOTICE_TEMPLATES")
public class NoticeTemplate implements Serializable, GenericEntity<NoticeTemplate> {

	private static final long serialVersionUID = -8178483665087087862L;

	@Transient
	private String busObjectCode = "NOT";

	@Id
	@Column(name = "NOT_RID_NOTICE_TEMPLATE", length = 25)
	private String noticeTemplateRid;

	@Column(name = "NOT_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "NOT_RID_MODULE", length = 25)
	private String moduleRid;

	@Column(name = "NOT_RID_SUB_MODULE", length = 25)
	private String subModuleRid;

	@Column(name = "NOT_RID_EVENT", length = 25)
	private String eventRid;
	
	@Column(name = "NOT_RID_STEP_OUTPUT_TYPE", length = 25)
	private String stepOutputTypeRid;

	@Column(name = "NOT_CDE_TEMPLATE", length = 10)
	private String templateCode;

	@Column(name = "NOT_NME_TEMPLATE", length = 256)
	private String templateName;

	@Column(name = "NOT_DSC_TEMPLATE", length = 1024)
	private String templateDescription;

	@Lob
	@Column(name = "NOT_TXT_TEMPLATE_HTML")
	private String templateHtml;

	@Column(name = "NOT_IND_DEFAULT", length = 1)
	private String isDefault;

	@Column(name = "NOT_IND_ACTIVE", length = 1)
	private String isActive;
	
	
	@Column(name = "NOT_CDE_MAIN_STATUS", length = 10)
	private String mainStatus;

	@Column(name = "NOT_CDE_SUB_STATUS", length = 10)
	private String subStatus;

	@Column(name = "NOT_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "NOT_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "NOT_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "NOT_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "NOT_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "NOT_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "NOT_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "NOT_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "NOT_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "NOT_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(NoticeTemplate source) {

		this.configurationRid = source.getConfigurationRid();
		this.moduleRid = source.getModuleRid();
		this.subModuleRid = source.getSubModuleRid();
		this.eventRid = source.getEventRid();
		this.templateCode = source.getTemplateCode();
		this.templateName = source.getTemplateName();
		this.templateDescription = source.getTemplateDescription();
		this.isDefault = source.getIsDefault();
		this.isActive = source.getIsActive();
		this.templateHtml = source.getTemplateHtml();
		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();
		this.stepOutputTypeRid=source.getStepOutputTypeRid();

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
		return this.getNoticeTemplateRid();
	}

	@Override
	public NoticeTemplate createNewInstance() {
		NoticeTemplate newInstance = new NoticeTemplate();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setNoticeTemplateRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
