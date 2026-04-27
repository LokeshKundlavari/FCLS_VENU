//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Workflows.java                         	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 20Dec2023                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.model.WorkflowAddionalFields;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_WORKFLOWS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class Workflows implements Serializable, GenericEntity<Workflows> {

	@Serial
	private static final long serialVersionUID = 8415244359286175088L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "WOR";

	@Id
	@Column(name = "WOR_RID_WORKFLOW", length = 25)
	@JsonProperty("ridWorkflow")
	@Schema(name = "ridWorkflow", description = "Workflow system generated id", example = "WOR00000001")
	private String ridWorkflow;
	
	@JoinColumn(name = "WOR_RID_MODULE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Modules.class)
	@JsonProperty("module")
	@Schema(name = "module", description = "Module RID related to this entity", example = "MOD00000001")
	private Modules module;
	
	@JoinColumn(name = "WOR_RID_SUB_MODULE")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubModules.class)
	@JsonProperty("subModule")
	@Schema(name = "subModule", description = "Sub-Module RID related to this entity", example = "SUM00000001")
	private SubModules subModule;
	
	@JoinColumn(name = "WOR_RID_EVENT")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = EventsEntity.class)
	@JsonProperty("event")
	@Schema(name = "event", description = "Event RID related to this entity", example = "EVE00000001")
	private EventsEntity event;

	@JoinColumn(name = "WOR_RID_CONFIGURATION")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = ConfigHeader.class)
	@JsonProperty("config")
	@Schema(name = "config", description = "Configuration Header RID related to this entity", example = "CH00000004")
	private ConfigHeader config;
	
	//Note: If no need to use the Foreign Key constraint the use this
//	@Column(name = "WOR_RID_MODULE", length = 25)
//	@JsonProperty("ridModule")
//	@Schema(name = "ridModule", description = "Module RID related to this entity", example = "MOD00000001")
//	private String ridModule;
	
//	@Column(name = "WOR_RID_SUB_MODULE", length = 25)
//	@JsonProperty("ridSubModule")
//	@Schema(name = "ridSubModule", description = "Sub-Module RID related to this entity", example = "SMOD00000001")
//	private String ridSubModule;
	
//	@Column(name = "WOR_RID_EVENT", length = 25)
//	@JsonProperty("ridEvent")
//	@Schema(name = "ridEvent", description = "Event RID related to this entity", example = "CH00000004")
//	private String ridEvent;
	
//	@Column(name = "WOR_RID_CONFIGURATION", length = 25)
//	@JsonProperty("ridConfig")
//	@Schema(name = "ridConfig", description = "Configuration Header RID related to this entity", example = "CH00000004")
//	private String ridConfig;
	
	@Column(name = "WOR_CDE_WORKFLOW", length = 10)
	@JsonProperty("code")
	@Schema(name = "code", description = "Workflow Code for this event", example = "CRE")
	private String code;

	@Column(name = "WOR_NME_WORKFLOW", length = 256)
	@JsonProperty("name")
	@Schema(name = "name", description = "Workflow Name for this event", example = "Create")
	private String name;

	@Column(name = "WOR_DSC_WORKFLOW", length = 1024)
	@JsonProperty("desc")
	@Schema(name = "desc", description = "Workflow Description for this event", example = "Create step for user creation")
	private String desc;
	
	@Column(name = "WOR_IND_DEFAULT", length = 1)
	@JsonProperty("isDefault")
	@Schema(name = "isDefault", description = "Is Default Workflow [Y, N]", example = "N")
	private String isDefault;
	
	@Column(name = "WOR_IND_ACTIVE", length = 1)
	@JsonProperty("isActive")
	@Schema(name = "isActive", description = "Is Active [Y, N]", example = "Y")
	private String isActive;

	@Column(name = "WOR_CDE_MAIN_STATUS", length = 5)
	@JsonProperty("mainStatus")
	@Schema(name = "mainStatus", description = "Main Status for the Workflow", example = "ACT")
	private String mainStatus;

	@Column(name = "WOR_CDE_SUB_STATUS", length = 5)
	@JsonProperty("subStatus")
	@Schema(name = "subStatus", description = "Sub Status for the Workflow", example = "COMP")
	private String subStatus;

	@Column(name = "WOR_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "WOR_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "WOR_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "WOR_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "WOR_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "WOR_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "WOR_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "WOR_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "WOR_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "WOR_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(Workflows source) {
//		this.ridModule = source.getRidModule();
//		this.ridSubModule = source.getRidSubModule();
//		this.ridEvent = source.getRidEvent();
//		this.ridConfig = source.getRidConfig();
		this.module = source.getModule();
		this.subModule = source.getSubModule();
		this.event = source.getEvent();
		this.config = source.getConfig();
		this.code = source.getCode();
		this.name = source.getName();
		this.desc = source.getDesc();
		this.isDefault = source.getIsDefault();
		this.isActive = source.getIsActive();
		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();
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

	@JsonIgnore
	@Override
	public String getId() {
		return this.getRidWorkflow();
	}

	@Override
	public Workflows createNewInstance() {
		Workflows newInstance = new Workflows();
		newInstance.setRidWorkflow(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}
	
	@Transient
	@JsonProperty("moreFields")
	@Schema(name = "moreFields", description = "Additional fields required for some transactions")
	private WorkflowAddionalFields moreFields;

	@Transient
	private String ridModule;

	public String getRidModule() {
		return this.getModule() != null ? this.getModule().getRidModule() : "";
	}

	@Transient
	private String ridSubModule;

	public String getRidSubModule() {
		return this.getSubModule() != null ? this.getSubModule().getRidSubModule() : "";
	}

	@Transient
	private String ridConfig;

	public String getRidConfig() {
		return this.getConfig() != null ? this.getConfig().getConfigRid() : "";
	}

	@Transient
	private String ridEvent;

	public String getRidEvent() {
		return this.getEvent() != null ? this.getEvent().getRidEvent() : "";
	}

}
