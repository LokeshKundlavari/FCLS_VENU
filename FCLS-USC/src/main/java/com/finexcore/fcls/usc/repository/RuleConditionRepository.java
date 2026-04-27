//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleConditionRepository					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 22 May 2024            					  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.RuleCondition;

public interface RuleConditionRepository extends GenericRepository<RuleCondition> {
//	List<RuleCondition> findByRidRuleDef(RuleDefinition ruleDefinition);

	List<RuleCondition> findByRuleDefinitionRidOrderByConditionSequenceAsc(String ruleDefinition);
	
	List<RuleCondition> findByRuleDefinitionRid(String ruleDefinition);
}
