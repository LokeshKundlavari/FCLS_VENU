//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventStepsRepository.java                   //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 04Jan2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.EventSteps;

import java.util.List;

@Repository
public interface EventStepsRepository extends GenericRepository<EventSteps> {

    @Query("SELECT e FROM EventSteps e WHERE e.ridEventStep = :ridEventStep AND e.isActive = 'Y' AND (e.isReviewStep = 'Y' OR e.isApprovalStep = 'Y')")
    EventSteps getApproverStep(@Param("ridEventStep") String ridEventStep);

}
