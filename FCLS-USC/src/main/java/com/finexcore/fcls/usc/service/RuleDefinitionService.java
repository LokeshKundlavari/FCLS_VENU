//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleDefinitionService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 22 May 2024                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface RuleDefinitionService {

	Response createRule(Object object);

	Response getRuleInquireData(Object object);

	Response getFilteredRuleDefinitions(Object object);

	Response updateBusinessObjectStatus(Object object);
	
	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);
	
	Response validate(Object object);

}
