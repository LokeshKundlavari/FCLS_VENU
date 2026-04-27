//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Steps.java                           		  //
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
@Table(name = "TLS_STEPS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class Steps implements GenericEntity<Steps> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "STE";

	@Id
	@Column(name = "STE_RID_STEP", length = 25)
	@JsonProperty("ridStep")
	@Schema(name = "ridStep", description = "A system generated id", example = "STE00000001")
	private String ridStep;

	@Column(name = "STE_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration RID", example = "CON00000001")
	private String ridConfig;

	@Column(name = "STE_CDE_STEP", length = 10)
	@JsonProperty("stepCode")
	@Schema(name = "stepCode", description = "Step Code", example = "APPRV")
	private String stepCode;

	@Column(name = "STE_NME_STEP", length = 256)
	@JsonProperty("stepName")
	@Schema(name = "stepName", description = "Step Name", example = "Approve")
	private String stepName;
	
	@Column(name = "STE_DSC_STEP", length = 1024)
	@JsonProperty("stepDesc")
	@Schema(name = "stepDesc", description = "Step description", example = "Approval Step")
	private String stepDesc;

	@Column(name = "STE_IND_INPUT_STEP", length = 1)
	@JsonProperty("isInputStep")
	@Schema(name = "isInputStep", description = "Is it input step [Y, N]", example = "Y")
	private String isInputStep;

	@Column(name = "STE_IND_REVIEW_STEP", length = 1)
	@JsonProperty("isReviewStep")
	@Schema(name = "isReviewStep", description = "Is it review step [Y, N]", example = "N")
	private String isReviewStep;

	@Column(name = "STE_IND_APPROVAL_STEP", length = 1)
	@JsonProperty("isApprovalStep")
	@Schema(name = "isApprovalStep", description = "Is it approval step [Y, N]", example = "N")
	private String isApprovalStep;

	@Column(name = "STE_IND_CUSTOM_STEP", length = 1)
	@JsonProperty("isCustomStep")
	@Schema(name = "isCustomStep", description = "Is it custom step [Y, N]", example = "N")
	private String isCustomStep;

	@Column(name = "STE_CDE_STEP_STATUS", length = 1)
	@JsonProperty("stepStatusCode")
	@Schema(name = "stepStatusCode", description = "Status code of the step", example = "APRVD")
	private String stepStatusCode;

	@Column(name = "STE_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "STE_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "STE_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "STE_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "STE_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "STE_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "STE_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "STE_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "STE_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "STE_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(Steps source) {
		this.ridConfig = source.getRidConfig();
		this.stepCode = source.getStepCode();
		this.stepName = source.getStepName();
		this.stepDesc = source.getStepDesc();
		this.isInputStep = source.getIsInputStep();
		this.isReviewStep = source.getIsReviewStep();
		this.isApprovalStep = source.getIsApprovalStep();
		this.isCustomStep = source.getIsCustomStep();
		this.stepStatusCode = source.getStepStatusCode();
		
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
		return this.getRidStep();
	}

	@Override
	public Steps createNewInstance() {
		Steps newInstance = new Steps();
		newInstance.setRidStep(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
