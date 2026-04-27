//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventHeader.java                         	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_EVENT_HEADER")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventHeader implements Serializable, GenericEntity<EventHeader> {

	private static final long serialVersionUID = 2120217270930518366L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "EVH";

	@Id
	@Column(name = "EVH_RID_EVENT_HEADER", length = 25)
	@JsonProperty("ridEventHeader")
	@Schema(name = "ridEventHeader", description = "Event Header system generated id", example = "EVH00000001")
	private String ridEventHeader;

	@Column(name = "EVH_RID_MODULE", length = 25)
	@JsonProperty("ridModule")
	@Schema(name = "ridModule", description = "Module RID related to this entity", example = "MOD00000001")
	private String ridModule;

	@Column(name = "EVH_RID_SUB_MODULE", length = 25)
	@JsonProperty("ridSubModule")
	@Schema(name = "ridSubModule", description = "Sub-Module RID related to this entity", example = "SMOD00000001")
	private String ridSubModule;

	@Column(name = "EVH_RID_EVENT", length = 25)
	@JsonProperty("ridEvent")
	@Schema(name = "ridEvent", description = "Event RID related to the event", example = "EVEO00000001")
	private String ridEvent;

	@Column(name = "EVH_CDE_EVENT_CODE", length = 5)
	@JsonProperty("eventCode")
	@Schema(name = "eventCode", description = "Event Code related to the event", example = "CRE")
	private String eventCode;

	@Column(name = "EVH_NUM_SEQUENCE_NO")
	@JsonProperty("seqNo")
	@Schema(name = "seqNo", description = "Event Sequence Number", example = "1")
	private Integer seqNo;

	@Column(name = "EVH_CDE_EVENT_STATUS", length = 5)
	@JsonProperty("status")
	@Schema(name = "status", description = "Event Header status, Allowed values [PEND, ACTIV]", example = "PEND")
	private String status;
	
	@Column(name = "EVH_RID_BUSINESS_OBJECT", length = 25)
	@JsonProperty("businessObjectRid")
	@Schema(name = "businessObjectRid", description = "Business object RID. Example RID of User, Teams, Branch, etc..", example = "PEND")
	private String businessObjectRid;
	
	@Column(name = "EVH_IND_SUBMIT", length = 1)
	@JsonProperty("isSubmit")
	@Schema(name = "isSubmit", description = "Business object RID. Example RID of User, Teams, Branch, etc..", example = "PEND")
	private String isSubmit;

	@Column(name = "EVH_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "EVH_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "EVH_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "EVH_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "EVH_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "EVH_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "EVH_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "EVH_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "EVH_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "EVH_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(EventHeader source) {
		this.ridModule = source.getRidModule();
		this.ridSubModule = source.getRidSubModule();
		this.ridEvent = source.getRidEvent();
		this.eventCode = source.getEventCode();
		this.seqNo = source.getSeqNo();
		this.status = source.getStatus();
		this.businessObjectRid=source.getBusinessObjectRid();
		this.isSubmit=source.getIsSubmit();
		
		this.createUserId = source.getCreateUserId();
		this.createTimeStamp = source.getCreateTimeStamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimeStamp = source.getUpdateTimeStamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();
	}

	@Override
	public String getId() {
		return this.getRidEventHeader();
	}

	@Override
	public EventHeader createNewInstance() {
		EventHeader newInstance = new EventHeader();
		newInstance.setRidEventHeader(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}
	
	@Transient
	private String workflowRid;

	public boolean isPending(){
		return Constants.STATUS_PEND.equalsIgnoreCase(this.getStatus());
	}

	public boolean isCompleted(){
		return Constants.STATUS_ACTIVE.equalsIgnoreCase(this.getStatus()) 
		|| Constants.STATUS_COMP.equalsIgnoreCase(this.getStatus());
	}

	public boolean isAborted(){
		return "ABORT".equalsIgnoreCase(this.getStatus());
	}
}
