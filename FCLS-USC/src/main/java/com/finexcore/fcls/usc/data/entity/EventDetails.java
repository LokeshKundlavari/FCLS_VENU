//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventDetails.java                           //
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
@Table(name = "TLS_EVENT_DETAILS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventDetails implements Serializable, GenericEntity<EventDetails> {

	private static final long serialVersionUID = 3695104160747647191L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "EVD";

	@Id
	@Column(name = "EVD_RID_EVENT_DETAILS", length = 25)
	@JsonProperty("ridEventDetails")
	@Schema(name = "ridEventDetails", description = "Event Details system generated id", example = "EVD00000001")
	private String ridEventDetails;

	@Column(name = "EVD_RID_EVENT", length = 25)
	@JsonProperty("ridEvent")
	@Schema(name = "ridEvent", description = "Event RID related to the event", example = "EVEO00000001")
	private String ridEvent;

	@Column(name = "EVD_RID_EVENT_STEP", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step RID related to the event", example = "EVSO00000001")
	private String ridEventStep="EVENT STEP RID";

	@Column(name = "EVD_IND_INITIAL_EVENT", length = 1)
	@JsonProperty("isInitialEvent")
	@Schema(name = "isInitialEvent", description = "Is it initial event?", example = "N")
	private String isInitialEvent;

	@Column(name = "EVD_IND_CHANGE_EVENT", length = 1)
	@JsonProperty("isChangeEvent")
	@Schema(name = "isChangeEvent", description = "Is it change event?", example = "N")
	private String isChangeEvent;

	@Column(name = "EVD_NME_EVENT_FIELD_NAME", length = 256)
	@JsonProperty("fieldName")
	@Schema(name = "fieldName", description = "Event field name", example = "Username")
	private String fieldName;

	@Column(name = "EVD_TXT_EVENT_FIELD_TYPE", length = 256)
	@JsonProperty("fieldType")
	@Schema(name = "fieldType", description = "Event field type", example = "String")
	private String fieldType;
	
	@Column(name = "EVD_TXT_EVENT_OPERATION_TYPE", length = 20)
	@JsonProperty("operationType")
	@Schema(name = "operationType", description = "Event operation type", example = "UPDATE,CREATE,DELETE")
	private String operationType;

	@JsonIgnore
	@Column(name = "EVD_TXT_EVENT_FIELD_VALUE", length = 10000)
	@JsonProperty("fieldValue")
	@Schema(name = "fieldValue", description = "Event field value", example = "Username")
	private String fieldValue;

	@Column(name = "EVD_TXT_EVENT_FIELD_OLD_VALUE", length = 8000)
	@JsonProperty("fieldValueOld")
	@Schema(name = "fieldValueOld", description = "Event field old value", example = "Username")
	private String fieldValueOld;

	@Column(name = "EVD_TXT_EVENT_FIELD_NEW_VALUE", length = 8000)
	@JsonProperty("fieldValueNew")
	@Schema(name = "fieldValueNew", description = "Event field new value", example = "Username")
	private String fieldValueNew;
	
	@Column(name = "EVD_RID_EVENT_HEADER", length = 25)
	private String eventHeaderRid;

	@Column(name = "EVD_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "EVD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "EVD_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "EVD_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "EVD_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "EVD_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "EVD_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "EVD_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "EVD_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "EVD_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(EventDetails source) {
		this.ridEvent = source.getRidEvent();
		this.ridEventStep = source.getRidEventStep();
		this.isInitialEvent = source.getIsInitialEvent();
		this.isChangeEvent = source.getIsChangeEvent();
		this.fieldName = source.getFieldName();
		this.fieldType = source.getFieldType();
		this.fieldValue = source.getFieldValue();
		this.fieldValueOld = source.getFieldValueOld();
		this.fieldValueNew = source.getFieldValueNew();
		this.eventHeaderRid=source.getEventHeaderRid();
		this.operationType=source.getOperationType();
		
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
		return this.getRidEventDetails();
	}

	@Override
	public EventDetails createNewInstance() {
		EventDetails newInstance = new EventDetails();
		newInstance.setRidEventDetails(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
