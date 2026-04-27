//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowSteps.java                      	  //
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

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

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
@Table(name = "TLS_WORKFLOW_STEPS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class WorkflowSteps implements Serializable, GenericEntity<WorkflowSteps> {

	private static final long serialVersionUID = -6321294581823382559L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "WOS";

	@Id
	@Column(name = "WOS_RID_WORKFLOW_STEPS", length = 25)
	@JsonProperty("ridWorkflowSteps")
	@Schema(name = "ridWorkflowSteps", description = "Workflow Step system generated id", example = "WOS00000001")
	private String ridWorkflowSteps;

	@Column(name = "WOS_RID_WORKFLOW", length = 25)
	@JsonProperty("ridWorkflow")
	@Schema(name = "ridWorkflow", description = "Workflow RID related to this entity", example = "WOR00000001")
	private String ridWorkflow;

	@Column(name = "WOS_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration Header RID related to this entity", example = "CH00000004")
	private String ridConfig;
	
	@Column(name = "WOS_RID_EVENT_STEPS", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step RID related to this entity", example = "EVS00000001")
	private String ridEventStep;
	
	@Column(name = "WOS_NUM_ORDER_NO")
	@JsonProperty("orderNo")
	@Schema(name = "orderNo", description = "Workflow steps order number", example = "1")
	private Integer orderNo;

	@Column(name = "WOS_CDE_WORKFLOW_STEP", length = 10)
	@JsonProperty("stepCode")
	@Schema(name = "stepCode", description = "Workflow Step Code for this event", example = "CRE")
	private String stepCode;

	@Column(name = "WOS_NME_WORKFLOW_STEP", length = 256)
	@JsonProperty("stepName")
	@Schema(name = "stepName", description = "Workflow Step Name for this event", example = "Create")
	private String stepName;

	@Column(name = "WOS_DSC_WORKFLOW_STEP", length = 1024)
	@JsonProperty("stepDesc")
	@Schema(name = "stepDesc", description = "Workflow Step Description for this event", example = "Create step for user creation")
	private String stepDesc;
	
	//@Column(name = "WOS_RID_STEP", length = 25)
	//@JsonProperty("stepRid")
	//@Schema(name = "stepRid", description = "RID of Event Step", example = "WOS00000002")
	//private String stepRid;

	@Column(name = "WOS_RID_STEP_PRED", length = 25)
	@JsonProperty("predStepRid")
	@Schema(name = "predStepRid", description = "RID of Predecessor Event Step", example = "WOS00000002")
	private String predStepRid;

	@Column(name = "WOS_RID_STEP_SUCC", length = 25)
	@JsonProperty("successorStepRid")
	@Schema(name = "successorStepRid", description = "RID of Successor Event Step", example = "WOS00000003")
	private String successorStepRid;

	@Column(name = "WOS_IND_INITIAL_STEP", length = 1)
	@JsonProperty("isInitialStep")
	@Schema(name = "isInitialStep", description = "Is it initial step [Y, N]", example = "N")
	private String isInitialStep;

	@Column(name = "WOS_IND_FINAL_STEP", length = 1)
	@JsonProperty("isFinalStep")
	@Schema(name = "isFinalStep", description = "Is it final step [Y, N]", example = "N")
	private String isFinalStep;

//	@Column(name = "WOS_IND_INPUT_STEP", length = 1)
//	@JsonProperty("isInputStep")
//	@Schema(name = "isInputStep", description = "Is it input step [Y, N]", example = "N")
//	private String isInputStep;
//
//	@Column(name = "WOS_IND_APPROVAL_STEP", length = 1)
//	@JsonProperty("isApprovalStep")
//	@Schema(name = "isApprovalStep", description = "Is it approval step [Y, N]", example = "N")
//	private String isApprovalStep;
//	
//	@Column(name = "WOS_IND_REVIEW_STEP", length = 1)
//	@JsonProperty("isReviewStep")
//	@Schema(name = "isReviewStep", description = "Is it review step [Y, N]", example = "N")
//	private String isReviewStep;
//
//	@Column(name = "WOS_IND_CUSTOM_STEP", length = 1)
//	@JsonProperty("isCustomStep")
//	@Schema(name = "isCustomStep", description = "Is it approval step [Y, N]", example = "N")
//	private String isCustomStep;
	
	@Column(name = "WOS_IND_ACTIVE", length = 1)
	@JsonProperty("isActive")
	@Schema(name = "isActive", description = "Is Active [Y, N]", example = "Y")
	private String isActive;

	@Column(name = "WOS_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "WOS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "WOS_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "WOS_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "WOS_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "WOS_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "WOS_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "WOS_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "WOS_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "WOS_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(WorkflowSteps source) {
		this.ridWorkflow = source.getRidWorkflow();
		this.ridConfig = source.getRidConfig();
		this.ridEventStep = source.getRidEventStep();
		this.orderNo = source.getOrderNo();
		this.stepCode = source.getStepCode();
		this.stepName = source.getStepName();
		this.stepDesc = source.getStepDesc();
		this.predStepRid = source.getPredStepRid();
		this.successorStepRid = source.getSuccessorStepRid();
		this.isInitialStep = source.getIsInitialStep();
		this.isFinalStep = source.getIsFinalStep();
//		this.isInputStep = source.getIsInputStep();
//		this.isApprovalStep = source.getIsApprovalStep();
//		this.isReviewStep=source.getIsReviewStep();
//		this.isCustomStep = source.getIsCustomStep();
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
		this.updateIP = source.getUpdateIP();
		
		this.predStepCode = source.getPredStepCode();
		this.successorStepCode = source.getSuccessorStepCode();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getRidWorkflowSteps();
	}

	@Override
	public WorkflowSteps createNewInstance() {
		WorkflowSteps newInstance = new WorkflowSteps();
		newInstance.setRidWorkflowSteps(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

	// Override equals and hashCode to compare specific fields
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		WorkflowSteps wfSteps = (WorkflowSteps) o;
		return Objects.equals(orderNo, wfSteps.getOrderNo())
				&& Objects.equals(predStepRid, wfSteps.getPredStepRid())
				&& Objects.equals(successorStepRid, wfSteps.getSuccessorStepRid());
	}

	@Override
	public int hashCode() {
		return Objects.hash(orderNo, predStepRid, successorStepRid);
	}
	
	@Transient
	private String predStepCode;
	
	@Transient
	private String successorStepCode;

}
