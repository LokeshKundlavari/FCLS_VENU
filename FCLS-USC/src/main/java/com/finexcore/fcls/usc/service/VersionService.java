//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : VersionService							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Raudha Ahmed	                              //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface VersionService {

	
	Response validateVersion(String version);
	
	Response apiVersion();
	
	Response apiDateTime();
}
