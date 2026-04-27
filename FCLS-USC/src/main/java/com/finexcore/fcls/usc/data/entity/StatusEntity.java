//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StatusEntity.java                           //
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
@Table(name = "TLS_STATUS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class StatusEntity implements GenericEntity<StatusEntity> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "STA";

	@Id
	@Column(name = "STA_RID_STATUS", length = 25)
	@JsonProperty("ridStatus")
	@Schema(name = "ridStatus", description = "A system generated id", example = "STA00000001")
	private String ridStatus;

	@Column(name = "STA_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration RID", example = "CON00000001")
	private String ridConfig;

	@Column(name = "STA_CDE_STATUS", length = 10)
	@JsonProperty("statusCode")
	@Schema(name = "statusCode", description = "Status Code", example = "CMPTD")
	private String statusCode;

	@Column(name = "STA_NME_STATUS", length = 256)
	@JsonProperty("statusName")
	@Schema(name = "statusName", description = "Status Name", example = "Completed")
	private String statusName;
	
	@Column(name = "STA_DSC_STATUS", length = 1024)
	@JsonProperty("statusDesc")
	@Schema(name = "statusDesc", description = "Status description", example = "Completed")
	private String statusDesc;

	@Column(name = "STA_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "STA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "STA_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "STA_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "STA_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "STA_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "STA_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "STA_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "STA_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "STA_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(StatusEntity source) {
		this.ridConfig = source.getRidConfig();
		this.statusCode = source.getStatusCode();
		this.statusName = source.getStatusName();
		this.statusDesc = source.getStatusDesc();
		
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
		return this.getRidStatus();
	}

	@Override
	public StatusEntity createNewInstance() {
		StatusEntity newInstance = new StatusEntity();
		newInstance.setRidStatus(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
