//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowStage.java                      	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 20Feb2024                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class WorkflowStage {
	
	private String ridModule;
	private String ridSubModule;
	private String ridEvent;
	private String ridBizObject;
	private String ridWorkflow;
	private String ridUserRole;
	private String isValidApprover;
	private String eventStepAction;
	private String eventStepComments;
	private String isAllowedToUpdate;
	private String isCreateEvent;
	private String isFinalUpdate;
	private String isAutomateWorkflow;
	private String automateWorkflowStepEnd;
	private String alreadyCreateCompleted;
	private String ridEventHeader;
	private List<WorkflowStageSteps> workflowStageSteps;
	
}