//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventStepHistory.java                    	  //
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
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_EVENT_STEP_HISTORY")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventStepHistory implements Serializable, GenericEntity<EventStepHistory> {

	private static final long serialVersionUID = -8891176275393088998L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "ESH";

	@Id
	@Column(name = "ESH_RID_EVENT_STEP_HIST", length = 25)
	@JsonProperty("ridEventStepHistory")
	@Schema(name = "ridEventStepHistory", description = "Event Step History system generated id", example = "ESH00000001")
	private String ridEventStepHistory;

	@Column(name = "ESH_RID_EVENT", length = 25)
	@JsonProperty("ridEvent")
	@Schema(name = "ridEvent", description = "Event RID related to the event", example = "EVEO00000001")
	private String ridEvent;

	@Column(name = "ESH_RID_WORKFLOW", length = 25)
	@JsonProperty("ridWorkflow")
	@Schema(name = "ridWorkflow", description = "Workflow RID related to transaction", example = "WFLO00000001")
	private String ridWorkflow;

	@Column(name = "ESH_RID_EVENT_STEP", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step RID related to event", example = "EVSO00000001")
	private String ridEventStep;

	@JoinColumn(name = "ESH_RID_USER")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = UsersEntity.class)
	@JsonProperty("user")
	@Schema(name = "user", description = "RID of the user who perform that workflow event step", example = "USE00000001")
	private UsersEntity user;
	
	@Column(name = "ESH_RID_USER_ROLE", length = 25)
	@JsonProperty("ridUserRole")
	@Schema(name = "ridUserRole", description = "User role RID that is currently use in event action", example = "USRO00000001")
	private String ridUserRole;

	@Column(name = "ESH_CDE_EVENT_STEP_ACTION", length = 5)
	@JsonProperty("stepAction")
	@Schema(name = "stepAction", description = "Event Step Action [APRVD, REJCD]", example = "APRVD")
	private String stepAction;

	//XXX reminder:
	// VARCHAR(MAX) remove this while working with oracle
	// comment the @Lob when working with MSSQL
	@Lob
	@Column(name = "ESH_TXT_STEP_COMMENTS")
	@JsonProperty("stepComments")
	@Schema(name = "stepComments", description = "Event step comments", example = "Test comment")
	private String stepComments;

	@Column(name = "ESH_RID_EVENT_HEADER", length = 25)
	private String eventHeaderRid;

	@Column(name = "ESH_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "ESH_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "ESH_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "ESH_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "ESH_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "ESH_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "ESH_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "ESH_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "ESH_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "ESH_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(EventStepHistory source) {
		this.ridEvent = source.getRidEvent();
		this.ridWorkflow = source.getRidWorkflow();
		this.ridEventStep = source.getRidEventStep();
		this.stepAction = source.getStepAction();
		this.stepComments = source.getStepComments();
		this.eventHeaderRid = source.getEventHeaderRid();
		this.user = source.getUser();
		this.ridUserRole = source.getRidUserRole();
		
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
		return this.getRidEventStepHistory();
	}

	@Override
	public EventStepHistory createNewInstance() {
		EventStepHistory newInstance = new EventStepHistory();
		newInstance.setRidEventStepHistory(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}