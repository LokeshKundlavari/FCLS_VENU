//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ReferenceFormatService					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface ReferenceFormatService   {
	public Response createReferenceFormat(Object req);
	public Response validateReferenceFormat(Object object);
	public Response generateReferenceNumber(Object object);
	public Response getAllReferenceFormat();
	public Response updateBusinessObjectStatus(Object object);
	public Response initiateUpdate(Object object);
	public Response completeUpdate(Object object);
	public Response compareObjects(Object object);
	public Response getReferenceFormatInquireData(Object object);
	public Response getFilteredReferenceFormat(Object object);
}
