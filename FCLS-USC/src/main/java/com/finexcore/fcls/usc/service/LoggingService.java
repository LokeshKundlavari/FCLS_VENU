//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LoggingService							  //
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

public interface LoggingService {
	Response updateLogLevel(Object object);
	Response getAllLogLevel(Object object);
	Response markAsActiveInactive(Object object);	
}
