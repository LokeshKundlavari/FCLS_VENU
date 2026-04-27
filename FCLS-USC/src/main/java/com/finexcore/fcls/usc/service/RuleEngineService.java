//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleEngineService							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 22 May 2024                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import java.util.Map;

import com.finexcore.fcls.usc.data.entity.RuleCondition;
import com.finexcore.fcls.usc.data.entity.RuleDefinition;
import com.finexcore.fcls.usc.data.model.Response;

public interface RuleEngineService {

	Response callRuleEngine(Object object);

	boolean ruleDefinitionEvaluator(RuleDefinition ruleDefinition, Map<String, Object> businessObjectData);

	boolean ruleConditionEvaluator(RuleCondition ruleCondition, Map<String, Object> businessObjectData);

	Response retrieveEventOutputTypes(Object object);

}
