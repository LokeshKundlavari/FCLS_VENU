//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventHeaderRepository.java                  //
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

import com.finexcore.fcls.usc.data.entity.EventHeader;

@Repository
public interface EventHeaderRepository extends GenericRepository<EventHeader> {

	boolean existsByEventCode(String eventCode);

	Optional<EventHeader> findFirstByRidEventAndBusinessObjectRidOrderBySeqNoDesc(String RidEvent,
			String businessObjectRid);

	List<EventHeader> findByRidEventAndBusinessObjectRid(String ridEvent, String businessObjectRid);

	EventHeader findByRidEventAndBusinessObjectRidAndStatus(String ridEvent, String businessObjectRid, String status);

	List<EventHeader> findByRidModuleAndRidSubModuleAndRidEventAndBusinessObjectRid(String ridModule,
			String ridSubModule, String eventRid, String businessObjectRid);

	List<EventHeader> findByRidModuleAndRidSubModule(String ridModule, String ridSubModule);

	List<EventHeader> findByRidModuleAndRidSubModuleAndRidEvent(String ridModule, String ridSubModule, String eventRid);

	@Query(value = "SELECT teh.EVH_RID_EVENT_HEADER FROM TLS_EVENT_HEADER teh WHERE NOT teh.EVH_CDE_EVENT_STATUS = 'PEND' AND teh.EVH_RID_EVENT = :eventRid", nativeQuery = true)
	List<String> findCompletedEventHeadersRidByEventRid(@Param("eventRid") String eventRid);

	@Query(value = "SELECT tes.EVS_IND_REVIEW_STEP, tes.EVS_IND_APPROVAL_STEP " + "FROM TLS_EVENT_STEPS tes "
			+ "WHERE tes.EVS_RID_EVENT_STEPS = (" + "  SELECT tws.WOS_RID_EVENT_STEPS "
			+ "  FROM TLS_WORKFLOW_STEPS tws " + "  WHERE tws.WOS_RID_WORKFLOW_STEPS = ("
			+ "    SELECT tesh.ESH_RID_EVENT_STEP " + "    FROM (" + "      SELECT tesh.* "
			+ "      FROM TLS_EVENT_STEP_HISTORY tesh " + "      WHERE tesh.ESH_RID_EVENT_HEADER = :eventHeader "
			+ "      ORDER BY tesh.ESH_TSP_REC_CREATE_TIMESTAMP DESC " + "      FETCH FIRST 2 ROWS ONLY "
			+ "    ) tesh " + "    WHERE tesh.ESH_CDE_EVENT_STEP_ACTION = 'PEND'" + "  )" + ")", nativeQuery = true)
	List<Object[]> findReviewAndApprovalStepsByEventHeader(@Param("eventHeader") String eventHeader);
	
	@Query(value = "SELECT teh.EVH_RID_EVENT_HEADER FROM TLS_EVENT_HEADER teh WHERE teh.EVH_RID_EVENT = :eventRid AND teh.EVH_CDE_EVENT_STATUS IN :statuses", nativeQuery = true)
	List<String> findEventHeadersByEventRidAndStatus(@Param("eventRid") String eventRid , @Param("statuses") List<String> statuses);
	
	List<EventHeader> findByBusinessObjectRidAndStatusIn(String businessObjectRid, List<String> statuses);
}
