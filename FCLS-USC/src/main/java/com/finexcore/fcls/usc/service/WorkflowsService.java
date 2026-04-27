//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowsService.java                       //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 20Dec2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.finexcore.fcls.usc.data.entity.Workflows;
import com.finexcore.fcls.usc.data.model.Response;

public interface WorkflowsService extends CommonService<Response, Workflows> {

	public ResponseEntity<Response> workflowDataGroupings(Object req);

	public ResponseEntity<Response> workflowAction(Object req);

	public Response workflowStage(Object request);

	Response getWorkflowInquireData(Object object);

	Response getFilteredWorkflows(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

}