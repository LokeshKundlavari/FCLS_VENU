//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowsRepository.java               	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.WorkflowSteps;

@Repository
public interface WorkflowStepsRepository extends GenericRepository<WorkflowSteps> {

	//WorkflowSteps findByRidWorkflowSteps(String ridWorkflowSteps);

	List<WorkflowSteps> findByRidWorkflowOrderByOrderNo(String ridWorkflow);

	//boolean existsByStepCode(String stepCode);

	WorkflowSteps findByStepCode(String stepCode);

	//List<WorkflowSteps> findByRidWorkflowAndIsApprovalStep(String ridWorkflow, String isApprovalStep);
			
	boolean existsByRidWorkflow(String ridWorkflow);
	
	boolean existsByRidWorkflowStepsAndRidWorkflow(String ridWorkflowSteps, String ridWorkflow);
	
	@Query("SELECT e.ridEventStep FROM WorkflowSteps e WHERE e.ridWorkflowSteps=?1")
    String findEventStepRid(String workflowStepRid);
	
	List<WorkflowSteps> findByRidWorkflow(String ridWorkflow);

}