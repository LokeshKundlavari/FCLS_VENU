//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RuleDefinitionRepository					  //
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

import com.finexcore.fcls.usc.data.entity.RuleDefinition;

public interface RuleDefinitionRepository extends GenericRepository<RuleDefinition> {

//	public RuleDefinition findByRuleCode(String ruleCode);
//	public RuleDefinition findByRidBusObject(String ridBusObject);
//	public RuleDefinition findByBusinessEventCode(String businessEventCode);
//	public List<RuleDefinition> findByRidBusEvent(String ridBusEvent);

	List<RuleDefinition> findByEventRidAndEventStepRidAndOutputTypeAndIsActive(String eventRid, String eventStepRid,
			String outputType, String isActive);

	List<RuleDefinition> findByEventRidAndEventStepRidIsNotNull(String eventRid);

}
