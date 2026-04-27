//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ConfigMessages                              //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : Aug2023                                     //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.util.Date;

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
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_CONFIG_MESSAGES")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class ConfigMessages implements Serializable, GenericEntity<ConfigMessages> {

	private static final long serialVersionUID = -3832199804644497937L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "MSG";

	@Id
	@Column(name = "MSG_RID_MESSAGE", length = 25)
	@JsonProperty("msgRid")
	@Schema(name = "msgRid", description = "Message RID", example = "005PYMTLURFV78B0000001343")
	@NotNull
	private String msgRid;

	@JoinColumn(name = "MSG_RID_CONFIG")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = ConfigHeader.class)
	@JsonProperty("msgRidConfig")
	private ConfigHeader msgRidConfig;

	@Column(name = "MSG_CDE_MESSAGE_MODULE", length = 10)
	@JsonProperty("msgModule")
	@Schema(name = "msgModule", description = "What module this message belong", example = "ALS")
	@NotNull
	private String msgModule;

	@Column(name = "MSG_CDE_MESSAGE_ID", unique = true, length = 15)
	@JsonProperty("msgCodeId")
	@Schema(name = "msgCodeId", description = "Message Code ID should be unique", example = "MSG000001")
	@NotNull
	private String msgCodeId;

	@Column(name = "MSG_CDE_MESSAGE_TYPE", length = 10)
	@JsonProperty("msgType")
	@Schema(name = "msgType", description = "Message Type", example = "WARN")
	@NotNull
	private String msgType;

	@Column(name = "MSG_DSC_MESSAGE_DESCRIPTION", length = 1024)
	@JsonProperty("msgDesc")
	@Schema(name = "msgDesc", description = "Message Description or the purpose of this message", example = "To validate the mandatory fields")
	@NotNull
	private String msgDesc;

	@Column(name = "MSG_DSC_DISPLAY_MSG_DESCRIPTION", length = 1024)
	@JsonProperty("msgDisplay")
	@Schema(name = "msgDisplay", description = "Message Display", example = "Mandatory field is missing [External Party ID].")
	@NotNull
	private String msgDisplay;

	@Column(name = "MSG_IND_MESSAGE_STATUS", length = 1)
	@JsonProperty("msgStatus")
	@Schema(name = "msgStatus", description = "Message Status if active (Y) or inactive (N)", example = "Y")
	@NotNull
	private String msgStatus;

	@Column(name = "MSG_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER1")
	@Nullable
	private String createUserId = "ADMIN";

	@Column(name = "MSG_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	@Nullable
	private String updateUserId;

	@Column(name = "MSG_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created", example = "15/09/2023 21:30")
	@Nullable
	private Date createTimeStamp;

	@Column(name = "MSG_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated", example = "15/09/2023 21:30")
	@Nullable
	private Date updateTimeStamp;

	@Column(name = "MSG_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	@Nullable
	private String createCountry;

	@Column(name = "MSG_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	@Nullable
	private String updateCountry;

	@Column(name = "MSG_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	@Nullable
	private String createLocation;

	@Column(name = "MSG_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	@Nullable
	private String updateLocation;

	@Column(name = "MSG_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP Address during creation", example = "192.168.1.1")
	@Nullable
	private String createIP;

	@Column(name = "MSG_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP Address during update", example = "192.168.1.1")
	@Nullable
	private String updateIP;

	@Override
	public void update(ConfigMessages source) {
		this.msgRidConfig = source.getMsgRidConfig();
		this.msgModule = source.getMsgModule();
		this.msgCodeId = source.getMsgCodeId();
		this.msgType = source.getMsgType();
		this.msgDesc = source.getMsgDesc();
		this.msgDisplay = source.getMsgDisplay();
		this.msgStatus = source.getMsgStatus();
		this.createUserId = source.getCreateUserId();
		this.updateUserId = source.getUpdateUserId();
		this.createTimeStamp = source.getCreateTimeStamp();
		this.updateTimeStamp = source.getUpdateTimeStamp();
		this.createCountry = source.getCreateCountry();
		this.updateCountry = source.getUpdateCountry();
		this.createLocation = source.getCreateLocation();
		this.updateLocation = source.getUpdateLocation();
		this.createIP = source.getCreateIP();
		this.updateIP = source.getUpdateIP();
	}

	@Override
	public String getId() {
		return this.getMsgRid();
	}

	@Override
	public ConfigMessages createNewInstance() {
		ConfigMessages newInstance = new ConfigMessages();
		newInstance.setMsgRid(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
