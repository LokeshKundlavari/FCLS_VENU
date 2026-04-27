//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventSteps.java                      	      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 04Jan2024                                   //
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
@Table(name = "TLS_EVENT_STEPS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventSteps implements Serializable, GenericEntity<EventSteps> {

	private static final long serialVersionUID = -6321294581823382559L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "EVS";

	@Id
	@Column(name = "EVS_RID_EVENT_STEPS", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step system generated id", example = "EVS00000001")
	private String ridEventStep;

	@Column(name = "EVS_RID_EVENT", length = 25)
	@JsonProperty("ridEvent")
	@Schema(name = "ridEvent", description = "Event RID related to this entity", example = "EVE00000001")
	private String ridEvent;

	@Column(name = "EVS_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration Header RID related to this entity", example = "CH00000004")
	private String ridConfig;

	@Column(name = "EVS_CDE_EVENT_STEP", length = 10)
	@JsonProperty("stepCode")
	@Schema(name = "stepCode", description = "Event Step Code for this event", example = "CRE")
	private String stepCode;

	@Column(name = "EVS_NME_EVENT_STEP", length = 256)
	@JsonProperty("stepName")
	@Schema(name = "stepName", description = "Event Step Name for this event", example = "Create")
	private String stepName;

	@Column(name = "EVS_DSC_EVENT_STEP", length = 1024)
	@JsonProperty("stepDesc")
	@Schema(name = "stepDesc", description = "Event Step Description for this event", example = "Create step for user creation")
	private String stepDesc;

	@Column(name = "EVS_IND_INPUT_STEP", length = 1)
	@JsonProperty("isInputStep")
	@Schema(name = "isInputStep", description = "Is it input step [Y, N]", example = "N")
	private String isInputStep;

	@Column(name = "EVS_IND_REVIEW_STEP", length = 1)
	@JsonProperty("isReviewStep")
	@Schema(name = "isReviewStep", description = "Is it review step [Y, N]", example = "N")
	private String isReviewStep;

	@Column(name = "EVS_IND_APPROVAL_STEP", length = 1)
	@JsonProperty("isApprovalStep")
	@Schema(name = "isApprovalStep", description = "Is it approval step [Y, N]", example = "N")
	private String isApprovalStep;

	@Column(name = "EVS_IND_CUSTOM_STEP", length = 1)
	@JsonProperty("isCustomStep")
	@Schema(name = "isCustomStep", description = "Is it approval step [Y, N]", example = "N")
	private String isCustomStep;
	
	@Column(name = "EVS_IND_ACTIVE", length = 1)
	@JsonProperty("isActive")
	@Schema(name = "isActive", description = "Is Active [Y, N]", example = "Y")
	private String isActive;

	@Column(name = "EVS_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "EVS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "EVS_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "EVS_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "EVS_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "EVS_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "EVS_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "EVS_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "EVS_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "EVS_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(EventSteps source) {
		this.ridEvent = source.getRidEvent();
		this.ridConfig = source.getRidConfig();
		this.stepCode = source.getStepCode();
		this.stepName = source.getStepName();
		this.stepDesc = source.getStepDesc();
		this.isInputStep = source.getIsInputStep();
		this.isReviewStep = source.getIsReviewStep();
		this.isApprovalStep = source.getIsApprovalStep();
		this.isCustomStep = source.getIsCustomStep();
		this.isActive = source.getIsActive();
		this.createUserId = source.getCreateUserId();
		this.createTimeStamp = source.getCreateTimeStamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimeStamp = source.getUpdateTimeStamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getCreateIP();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getRidEventStep();
	}

	@Override
	public EventSteps createNewInstance() {
		EventSteps newInstance = new EventSteps();
		newInstance.setRidEventStep(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}