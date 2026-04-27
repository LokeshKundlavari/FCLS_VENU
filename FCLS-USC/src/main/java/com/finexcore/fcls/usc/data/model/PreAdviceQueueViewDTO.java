//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : PreAdviceQueueData.java                     //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 28Aug2024                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "VLS_PRE_ADVICE_QUEUE")
@Data
public class PreAdviceQueueViewDTO {

	@Id
	@Column(name = "EVENT_HEADER_RID")
	private String eventHeaderRid;

	@Column(name = "EVENT_RID")
	private String eventRid;

	@Column(name = "EVENT_NAME")
	private String eventName;

	@Column(name = "DEAL_NAME")
	private String dealName;

	@Column(name = "FACILITY_NAME")
	private String facilityName;

	@Column(name = "CUSTOMER_NAME")
	private String customerName;

	@Column(name = "LOAN_RID")
	private String loanRid;

	@Column(name = "LEGACY_RID")
	private String legacyRid;

	@Column(name = "LEGACY_REFERENCE")
	private String legacyReference;

	@Column(name = "CURRENCY_CODE")
	private String currencyCode;
	
	@Column(name = "WORKFLOW_RID")
	private String workflowRid;

	@Column(name = "IS_SUBMIT")
	private String isSubmit;

	@Column(name = "EVENT_STATUS")
	private String eventStatus;

	@Column(name = "WORKFLOW_STATUS")
	private String workflowStatus;

	@Column(name = "CREATED_USER")
	private String createdUser;

	@Column(name = "CREATED_TIMESTAMP")
	private LocalDateTime createdTimestamp;

	@Column(name = "REVIEWED_USER")
	private String reviewedUser;

	@Column(name = "REVIEWED_TIMESTAMP")
	private LocalDateTime reviewedTimestamp;

	@Column(name = "APPROVED_USER")
	private String approvedUser;

	@Column(name = "APPROVED_TIMESTAMP")
	private LocalDateTime approvedTimestamp;

}