//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : GlobalParameterService					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface GlobalParameterService {

	Response createGlobalParameters(Object object);

	Response getGlobalParametersInquireData(Object object);

	Response getGlobalValuesInquireData(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response comapreObjects(Object object);
	
	Response getFilteredGlobalParameters(Object object);
	
	String extractGlobalParameter(String parameterCode , String moduleRid,String branchRid);

}
