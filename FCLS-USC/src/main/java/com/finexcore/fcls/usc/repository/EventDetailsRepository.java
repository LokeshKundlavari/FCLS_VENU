//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventDetailsRepository.java                 //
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

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.EventDetails;

@Repository
public interface EventDetailsRepository extends GenericRepository<EventDetails> {
	
	List<EventDetails> findByEventHeaderRid(String eventHeaderRid);

}
