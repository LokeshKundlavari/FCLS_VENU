//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventStepHistoryRepository.java             //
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

import com.finexcore.fcls.usc.data.entity.EventStepHistory;

@Repository
public interface EventStepHistoryRepository extends GenericRepository<EventStepHistory> {

	Optional<EventStepHistory> findFirstByEventHeaderRidAndRidEventStepOrderByCreateTimeStampDesc(String eventHeaderRid,
			String ridEventStep);

	Optional<EventStepHistory> findFirstByEventHeaderRidAndRidWorkflow(String eventHeaderRid, String ridEventStep);

	List<EventStepHistory> findByEventHeaderRid(String eventHeaderRid);

	List<EventStepHistory> findTop2ByEventHeaderRidOrderByCreateTimeStampDesc(String eventHeaderRid);

	@Query(value = "SELECT COUNT(*) FROM TLS_EVENT_STEP_HISTORY teh WHERE teh.ESH_RID_EVENT_HEADER = :eventHeaderRid", nativeQuery = true)
	int findCountBasedOnEventHeaderRid(@Param("eventHeaderRid") String eventHeaderRid);

	Optional<EventStepHistory> findFirstByEventHeaderRid(String eventHeaderRid);

	@Query(value = """
			SELECT tesh.ESH_RID_EVENT_STEP, tesh.ESH_CDE_EVENT_STEP_ACTION, tesh.ESH_TXT_STEP_COMMENTS,
			tu.USE_RID_USER, tu.USE_CDE_USER_ID, tu.USE_NME_FIRST_NAME, tu.USE_NME_LAST_NAME,
			tur.URO_NME_ROLE, tur.URO_NUM_ROLE_GRADE, tesh.ESH_TSP_REC_CREATE_TIMESTAMP
			FROM TLS_EVENT_STEP_HISTORY tesh
			LEFT JOIN TLS_USERS tu ON tesh.ESH_RID_USER = tu.USE_RID_USER
			LEFT JOIN TLS_USER_ROLES tur ON tesh.ESH_RID_USER_ROLE = tur.URO_RID_USER_ROLE
			WHERE
			tesh.ESH_RID_EVENT_HEADER = :eventHeader
			ORDER BY tesh.ESH_TSP_REC_CREATE_TIMESTAMP desc
					""", nativeQuery = true)
	List<Object[]> getStepHistoryOfEvent(@Param("eventHeader") String eventHeaderRid);

	@Query(value = """
			SELECT COUNT(*) FROM TLS_EVENT_STEP_HISTORY teh WHERE teh.ESH_RID_EVENT_HEADER = :eventHeaderRid
			AND teh.ESH_RID_WORKFLOW = :ridWorkflow AND teh.ESH_RID_EVENT_STEP = :ridEventStep
			AND teh.ESH_CDE_EVENT_STEP_ACTION = :stepAction""", nativeQuery = true)
	int countApprovedSteps(@Param("eventHeaderRid") String eventHeaderRid, @Param("ridWorkflow") String ridWorkflow,
					  @Param("ridEventStep") String ridEventStep, @Param("stepAction") String stepAction);


}
