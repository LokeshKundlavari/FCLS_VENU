//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventHeaderService.java                     //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 18Dec2023                                   //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.finexcore.fcls.usc.data.entity.EventHeader;
import com.finexcore.fcls.usc.data.model.Response;

public interface EventHeaderService extends CommonService<Response, EventHeader> {
	
	Response createEventHeaderRecord(Object object);
	
	EventHeader doCreateEventHeaderRecord(EventHeader eventHeader, String userRid);
	
	Response getEventsByStatus(JsonNode req);
	
	EventHeader fetchActiveEventHeaderForBusinessObject(String eventRid, String businessObjectRid);
}