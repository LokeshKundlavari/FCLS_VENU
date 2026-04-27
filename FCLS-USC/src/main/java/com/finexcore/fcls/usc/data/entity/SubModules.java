//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubModules.java                         	  //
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
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_SUB_MODULES")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class SubModules implements Serializable, GenericEntity<SubModules> {

	private static final long serialVersionUID = -2198715436316320869L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "SUM";

	@Id
	@Column(name = "SUM_RID_SUB_MODULE", length = 25)
	@JsonProperty("ridSubModule")
	@Schema(name = "ridSubModule", description = "Sub-Module system generated id", example = "SUM00000001")
	private String ridSubModule;

	@Column(name = "SUM_RID_MODULE", length = 25)
	@JsonProperty("ridModule")
	@Schema(name = "ridModule", description = "Module related to this entity", example = "MOD00000001")
	private String ridModule;

	@Column(name = "SUM_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration Header RID related to this entity", example = "CH00000004")
	private String ridConfig;

	@Column(name = "SUM_CDE_SUBMODULE_CODE", length = 10)
	@JsonProperty("subModuleCode")
	@Schema(name = "subModuleCode", description = "Sub-Module Code", example = "WRFLO")
	private String subModuleCode;

	@Column(name = "SUM_CDE_SUBMODULE_RID_CODE", length = 3)
	@JsonProperty("subModuleRidCode")
	@Schema(name = "subModuleRidCode", description = "Sub-Module RID Code, that will be use in generating RID", example = "001")
	private String subModuleRidCode;

	@Column(name = "SUM_DSC_SUBMODULE_NAME", length = 256)
	@JsonProperty("subModuleName")
	@Schema(name = "subModuleName", description = "Sub-Module Name", example = "Workflow Orchestration")
	private String subModuleName;

	@Column(name = "SUM_DSC_SUMULE_DESCRIPTION", length = 5000)
	@JsonProperty("subModuleDesc")
	@Schema(name = "subModuleDesc", description = "Sub-Module description", example = "For workflow orchestration")
	private String subModuleDesc;

	@Column(name = "SUM_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "SUM_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "SUM_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "SUM_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "SUM_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "SUM_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "SUM_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "SUM_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "SUM_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "SUM_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(SubModules source) {
		this.ridModule = source.getRidModule();
		this.ridConfig = source.getRidConfig();
		this.subModuleCode = source.getSubModuleCode();
		this.subModuleRidCode = source.getSubModuleRidCode();
		this.subModuleName = source.getSubModuleName();
		this.subModuleDesc = source.getSubModuleDesc();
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
		return this.getRidSubModule();
	}

	@Override
	public SubModules createNewInstance() {
		SubModules newInstance = new SubModules();
		newInstance.setRidSubModule(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
