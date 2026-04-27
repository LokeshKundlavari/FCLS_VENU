//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApprovalMatrix.java                         //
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
import java.math.BigDecimal;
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
@Table(name = "TLS_APPROVAL_MATRIX")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class ApprovalMatrix implements Serializable, GenericEntity<ApprovalMatrix> {

	private static final long serialVersionUID = -8332500191030882777L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "APM";

	@Id
	@Column(name = "APM_RID_APPROVAL_MATRIX", length = 25)
	@JsonProperty("ridApprovalMatrix")
	@Schema(name = "ridApprovalMatrix", description = "Approval Matrix a system generated id", example = "APM00000001")
	private String ridApprovalMatrix;

	@Column(name = "APM_RID_CONFIGURATION", length = 25)
	@JsonProperty("ridConfig")
	@Schema(name = "ridConfig", description = "Configuration Header RID related to this entity", example = "CH00000004")
	private String ridConfig;

	@Column(name = "APM_RID_MODULE", length = 25)
	@JsonProperty("ridModule")
	@Schema(name = "ridModule", description = "Module RID related to this entity", example = "MOD00000001")
	private String ridModule;

	@Column(name = "APM_RID_SUB_MODULE", length = 25)
	@JsonProperty("ridSubModule")
	@Schema(name = "ridSubModule", description = "Sub-Module RID related to this entity", example = "SMOD00000001")
	private String ridSubModule;

	@Column(name = "APM_RID_WORKFLOW", length = 25)
	@JsonProperty("ridWorkflow")
	@Schema(name = "ridWorkflow", description = "Workflow RID related to transaction", example = "WFLO00000001")
	private String ridWorkflow;

	@Column(name = "APM_RID_EVENT_STEP", length = 25)
	@JsonProperty("ridEventStep")
	@Schema(name = "ridEventStep", description = "Event Step RID related to event", example = "EVSO00000001")
	private String ridEventStep;

	@Column(name = "APM_CDE_APPROVAL_MATRIX", length = 10)
	@JsonProperty("code")
	@Schema(name = "code", description = "Approval Matrix Code", example = "DFLT")
	private String code;

	@Column(name = "APM_NME_APPROVAL_MATRIX", length = 256)
	@JsonProperty("name")
	@Schema(name = "name", description = "Approval Matrix Name", example = "Default Approval")
	private String name;

	@Column(name = "APM_DSC_APPROVAL_MATRIX", length = 1024)
	@JsonProperty("desc")
	@Schema(name = "desc", description = "Approval Matrix Description", example = "Default Approval Matrix")
	private String desc;

	@Column(name = "APM_NUM_ORDER_NO")
	@JsonProperty("orderNo")
	@Schema(name = "orderNo", description = "Approval Matrix Order Number for Rule", example = "1")
	private Integer orderNo;

	@Column(name = "APM_CDE_BRANCH", length = 10)
	@JsonProperty("branchCode")
	@Schema(name = "branchCode", description = "Branch Code related to event", example = "400")
	private String branchCode;

	@Column(name = "APM_CDE_DEPARTMENT", length = 10)
	@JsonProperty("deptCode")
	@Schema(name = "deptCode", description = "Department Code related to event", example = "DEPT1")
	private String deptCode;

	@Column(name = "APM_CDE_CURRENCY", length = 10)
	@JsonProperty("currencyCode")
	@Schema(name = "currencyCode", description = "Currency Code related to event", example = "AED")
	private String currencyCode;

	@Column(name = "APM_AMT_EVENT_AMOUNT")
	@JsonProperty("eventAmount")
	@Schema(name = "eventAmount", description = "Amount for this event", example = "1000")
	private BigDecimal eventAmount;

	@Column(name = "APM_AMT_OUR_SHARE_AMOUNT")
	@JsonProperty("shareAmount")
	@Schema(name = "shareAmount", description = "Share Amount for this event", example = "1000")
	private BigDecimal shareAmount;

	@Column(name = "APM_IND_CREATOR_APPROVE", length = 1)
	@JsonProperty("isCreatorApprove")
	@Schema(name = "isCreatorApprove", description = "Can creator allow to  approve", example = "N")
	private String isCreatorApprove;

	@Column(name = "APM_IND_PROCESSOR_APPROVE", length = 1)
	@JsonProperty("isProcessorApprove")
	@Schema(name = "isProcessorApprove", description = "Can processor allow to approve", example = "N")
	private String isProcessorApprove;

	@Column(name = "APM_IND_SEQUENTIAL_APPROVALS", length = 1)
	@JsonProperty("isSequentialApproval")
	@Schema(name = "isSequentialApproval", description = "Is it sequential approval", example = "N")
	private String isSequentialApproval;

	@Column(name = "APM_NUM_APPROVERS")
	@JsonProperty("noOfApprovers")
	@Schema(name = "noOfApprovers", description = "Number of approvers", example = "2")
	private Integer noOfApprovers;

	@Column(name = "APM_NUM_GRADE")
	@JsonProperty("approverGrade")
	@Schema(name = "approverGrade", description = "Approver Grade", example = "5")
	private Integer approverGrade;
	
	//XXX: Commented it out as this is not existing in oracle. @Charm 13March2024
//	@Column(name = "APM_CDE_MAIN_STATUS", length = 5)
//	@JsonProperty("mainStatus")
//	@Schema(name = "mainStatus", description = "Main Status", example = "ACT")
//	private String mainStatus;
//
//	@Column(name = "APM_CDE_SUB_STATUS", length = 5)
//	@JsonProperty("subStatus")
//	@Schema(name = "subStatus", description = "Sub Status", example = "COMP")
//	private String subStatus;

	@Column(name = "APM_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "APM_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "APM_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "APM_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "APM_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "APM_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "APM_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "APM_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "APM_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "APM_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(ApprovalMatrix source) {
		this.ridConfig = source.getRidConfig();
		this.ridModule = source.getRidModule();
		this.ridSubModule = source.getRidSubModule();
		this.ridWorkflow = source.getRidWorkflow();
		this.ridEventStep = source.getRidEventStep();
		this.code = source.getCode();
		this.name = source.getName();
		this.desc = source.getDesc();
		this.orderNo = source.getOrderNo();
		this.branchCode = source.getBranchCode();
		this.deptCode = source.getDeptCode();
		this.currencyCode = source.getCurrencyCode();
		this.eventAmount = source.getEventAmount();
		this.shareAmount = source.getShareAmount();
		this.isCreatorApprove = source.getIsCreatorApprove();
		this.isProcessorApprove = source.getIsProcessorApprove();
		this.isSequentialApproval = source.getIsSequentialApproval();
		this.noOfApprovers = source.getNoOfApprovers();
		this.approverGrade = source.getApproverGrade();
		
		//XXX: Commented it out as this is not existing in oracle. @Charm 13March2024
//		this.mainStatus=source.getMainStatus();
//		this.subStatus=source.getSubStatus();
		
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
		return this.getRidApprovalMatrix();
	}

	@Override
	public ApprovalMatrix createNewInstance() {
		ApprovalMatrix newInstance = new ApprovalMatrix();
		newInstance.setRidApprovalMatrix(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

	@Transient
	@JsonProperty("ranks")
	@Schema(name = "ranks", description = "List of Approver Ranks", example = "3, 5, 6")
	private Object ranks;

}
