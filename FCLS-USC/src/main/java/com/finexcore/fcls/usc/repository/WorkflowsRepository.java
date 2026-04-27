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
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.EventsEntity;
import com.finexcore.fcls.usc.data.entity.Modules;
import com.finexcore.fcls.usc.data.entity.SubModules;
import com.finexcore.fcls.usc.data.entity.Workflows;

@Repository
public interface WorkflowsRepository extends GenericRepository<Workflows> {

	boolean existsByModuleAndSubModuleAndEvent(Modules module, SubModules subModule, EventsEntity event);

	boolean existsByCode(String code);

	Optional<Workflows> findByModuleAndSubModuleAndEvent(Modules module, SubModules subModule, EventsEntity event);

	@Query("SELECT wf FROM Workflows wf WHERE wf.module = :module AND wf.subModule = :subModule AND wf.event = :event AND wf.isDefault = 'Y' AND wf.isActive = 'Y'")
	Optional<Workflows> getDefaultWorkflow(@Param("module") Modules module, @Param("subModule") SubModules subModule,
			@Param("event") EventsEntity event);

	Workflows findByModuleAndSubModuleAndEventAndIsDefaultAndIsActive(Modules module, SubModules subModule,
			EventsEntity event, String isDefault, String isActive);

	@Query(value = """
			SELECT tw.WOR_RID_WORKFLOW, te.EVE_CDE_EVENT,tws.WOS_RID_WORKFLOW_STEPS, tws.WOS_NUM_ORDER_NO,
			tws.WOS_CDE_WORKFLOW_STEP, tws.WOS_RID_STEP_PRED, tws.WOS_RID_STEP_SUCC, tws.WOS_IND_INITIAL_STEP,
			tws.WOS_IND_FINAL_STEP, tws.WOS_NME_WORKFLOW_STEP
			FROM TLS_WORKFLOWS tw, TLS_EVENTS te, TLS_WORKFLOW_STEPS tws
			WHERE
			tw.WOR_RID_EVENT = te.EVE_RID_EVENT AND tws.WOS_RID_WORKFLOW = TW.WOR_RID_WORKFLOW
			AND
			tw.WOR_RID_MODULE = :module AND tw.WOR_RID_SUB_MODULE = :subModule AND tw.WOR_RID_EVENT = :event
						""", nativeQuery = true)
	List<Object[]> getWorkflowAndSteps(@Param("module") String module, @Param("subModule") String subModule,
			@Param("event") String event);

	@Query(value = """
			SELECT tw.WOR_RID_WORKFLOW, te.EVE_CDE_EVENT,
			tws.WOS_RID_WORKFLOW_STEPS, tws.WOS_NUM_ORDER_NO, tws.WOS_CDE_WORKFLOW_STEP, tws.WOS_RID_STEP_PRED, tws.WOS_RID_STEP_SUCC, tws.WOS_IND_INITIAL_STEP,
			tws.WOS_IND_FINAL_STEP, tws.WOS_NME_WORKFLOW_STEP
			FROM TLS_WORKFLOWS tw, TLS_EVENTS te, TLS_WORKFLOW_STEPS tws
			WHERE
			tw.WOR_RID_EVENT = te.EVE_RID_EVENT AND tws.WOS_RID_WORKFLOW = TW.WOR_RID_WORKFLOW
			AND
			tw.WOR_RID_WORKFLOW = :workflow
									""", nativeQuery = true)
	List<Object[]> getWorkflowAndSteps(@Param("workflow") String workflow);

}