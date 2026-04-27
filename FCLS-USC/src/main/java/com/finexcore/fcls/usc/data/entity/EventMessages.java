//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventMessages.java                          //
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
@Table(name = "TLS_EVENT_MESSAGES")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventMessages implements Serializable, GenericEntity<EventMessages> {

	private static final long serialVersionUID = 4128221415492851950L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "EVM";

	@Id
	@Column(name = "EVM_RID_EVENT_MSG", length = 25)
	@JsonProperty("ridEventMsg")
	@Schema(name = "ridEventMsg", description = "Event Details system generated id", example = "EVM00000001")
	private String ridEventMsg;

	@Column(name = "EVM_RID_EVENT_STEP", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step RID related to the event", example = "EVSO00000001")
	private String ridEventStep;

	@Column(name = "EVM_CDE_MESSAGE_CODE", length = 10)
	@JsonProperty("msgCode")
	@Schema(name = "msgCode", description = "Event Message Code", example = "EVEMSG")
	private String msgCode;

	@Column(name = "EVM_CDE_MESSAGE_TYPE", length = 5)
	@JsonProperty("msgType")
	@Schema(name = "msgType", description = "Message type code, valid values are [ERROR, WARN, INFO]", example = "INFO")
	private String msgType;

	@Column(name = "EVM_CDE_MESSAGE_STATUS", length = 5)
	@JsonProperty("status")
	@Schema(name = "status", description = "Message status particularly for warning messages, valid values are [ACK, NACK, READ,UREAD]", example = "READ")
	private String status;

	@Column(name = "EVM_TXT_MESSAGE", length = 5000)
	@JsonProperty("messages")
	@Schema(name = "message", description = "Event message", example = "Test message")
	private String message;

	@Column(name = "EVM_UID_ACTIONED_BY", length = 36)
	@JsonProperty("actionByUserId")
	@Schema(name = "actionByUserId", description = "User who performed the action", example = "XUSER")
	private String actionByUserId;

	@Column(name = "EVM_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "EVM_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "EVM_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "EVM_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "EVM_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "EVM_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "EVM_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "EVM_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "EVM_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "EVM_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(EventMessages source) {
		this.ridEventStep = source.getRidEventStep();
		this.msgCode = source.getMsgCode();
		this.msgType = source.getMsgType();
		this.status = source.getStatus();
		this.message = source.getMessage();
		this.actionByUserId = source.getActionByUserId();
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
		return this.getRidEventMsg();
	}

	@Override
	public EventMessages createNewInstance() {
		EventMessages newInstance = new EventMessages();
		newInstance.setRidEventMsg(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
