//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ObjectEventStatus.java                      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 06June2024                                  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "TLS_OBJECT_EVENT_STATUS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class ObjectEventStatus implements GenericEntity<ObjectEventStatus> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "OES";

	@Id
	@Column(name = "OES_RID_OESTUS_MAPPING", length = 25)
	@JsonProperty("ridObjectEventStatus")
	@Schema(name = "ridObjectEventStatus", description = "A system generated id", example = "STE00000001")
	private String ridObjectEventStatus;

	@Column(name = "OES_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration RID", example = "CON00000001")
	private String ridConfig;

	@Column(name = "OES_CDE_MODULE", length = 5)
	@JsonProperty("moduleCode")
	@Schema(name = "moduleCode", description = "Module Code", example = "APS")
	private String moduleCode;

	@Column(name = "OES_CDE_SUB_MODULE", length = 5)
	@JsonProperty("subModuleCode")
	@Schema(name = "subModuleCode", description = "Sub Module Code", example = "USE")
	private String subModuleCode;

	@Column(name = "OES_CDE_OBJECT_MAIN_OESTUS", length = 5)
	@JsonProperty("objectMainStatusCode")
	@Schema(name = "objectMainStatusCode", description = "Business Object Main Status", example = "ACTVE")
		private String objectMainStatusCode;

	@Column(name = "OES_CDE_OBJECT_SUB_OESTUS", length = 5)
	@JsonProperty("objectSubStatusCode")
	@Schema(name = "objectSubStatusCode", description = "Business Object Sub Status", example = "APPRV")
	private String objectSubStatusCode;

	@Column(name = "OES_CDE_EVENT_MAIN_OESTUS", length = 5)
	@JsonProperty("eventMainStatus")
	@Schema(name = "eventMainStatus", description = "Event Main Status", example = "APPRV")
	private String eventMainStatus;

	@Column(name = "OES_CDE_EVENT_SUB_OESTUS", length = 5)
	@JsonProperty("eventSubStatus")
	@Schema(name = "eventSubStatus", description = "Event Sub Status", example = "APPRV")
	private String eventSubStatus;

	@Column(name = "OES_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "OES_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "OES_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "OES_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "OES_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "OES_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "OES_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "OES_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "OES_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "OES_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(ObjectEventStatus source) {
		this.ridConfig = source.getRidConfig();
		this.moduleCode = source.getModuleCode();
		this.subModuleCode = source.getSubModuleCode();
		this.objectMainStatusCode = source.getObjectMainStatusCode();
		this.objectSubStatusCode = source.getObjectSubStatusCode();
		this.eventMainStatus = source.getEventMainStatus();
		this.eventSubStatus = source.getEventSubStatus();
		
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
		return this.getRidObjectEventStatus();
	}

	@Override
	public ObjectEventStatus createNewInstance() {
		ObjectEventStatus newInstance = new ObjectEventStatus();
		newInstance.setRidObjectEventStatus(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
