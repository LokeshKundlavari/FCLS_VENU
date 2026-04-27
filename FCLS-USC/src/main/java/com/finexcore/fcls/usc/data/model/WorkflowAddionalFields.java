//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowAddionalFields.java                 //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 08Jan2024            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class WorkflowAddionalFields {
	
	@Nullable
	@JsonProperty("ridWorkflowStep")
	@Schema(name = "ridWorkflowStep", description = "Workflow Step RID related to this event", example = "WUS00000001")
	private String ridWorkflowStep;
	
	@Nullable
	@JsonProperty("ridBusiness")
	@Schema(name = "ridBusiness", description = "RID of the Business transaction", example = "WUS00000001")
	private String ridBusiness;
	
	@Nullable
	@JsonProperty("eventStepAction")
	@Schema(name = "eventStepStatus", description = "Main status based on the action performed. [APRVD, REJCD]", example = "APRVD")
	private String eventStepAction;
	
	@Nullable
	@JsonProperty("eventStepStatus")
	@Schema(name = "eventStepStatus", description = "Main status based on the action performed. [PEND, REVIEWED, APPROVED, COMPLETED]", example = "REVIEWED")
	private String eventStepStatus;
	
	@Nullable
	@JsonProperty("eventStepComment")
	@Schema(name = "eventStepComment", description = "Comment everytime user perform Approve or Reject", example = "All good. Approved.")
	private String eventStepComment;
	
}
