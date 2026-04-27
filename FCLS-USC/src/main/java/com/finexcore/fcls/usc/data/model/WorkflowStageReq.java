//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowStageReq.java                       //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 08Jan2024                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class WorkflowStageReq {
	
	private String ridModule;
	private String ridSubModule;
	private String ridEvent;
	private String ridBizObject;
	private String ridUserRole;
	private String ridWorkflow;
	private String ridEventHeader;
	
}