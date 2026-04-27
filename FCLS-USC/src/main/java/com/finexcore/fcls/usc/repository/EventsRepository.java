//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventsRepository.java                 	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.EventsEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventsRepository extends GenericRepository<EventsEntity> {

	boolean existsByRidModuleAndRidSubModuleAndRidEvent(String moduleRid, String ridSubModule, String eventRid);

	//boolean existsByEventCode(String eventCode);
	
	boolean existsByRidEvent(String ridEvent);

	List<EventsEntity> findByRidModuleAndRidSubModule(String moduleRid, String ridSubModule);

}