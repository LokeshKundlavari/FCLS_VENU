//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventStepsService.java                  	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 04Jan2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.finexcore.fcls.usc.data.entity.EventSteps;
import com.finexcore.fcls.usc.data.model.Response;

public interface EventStepsService extends CommonService<Response, EventSteps> {

	Response initiateUpdate(JsonNode object);
	
	Response completeUpdate(JsonNode jsonNode);
	
}