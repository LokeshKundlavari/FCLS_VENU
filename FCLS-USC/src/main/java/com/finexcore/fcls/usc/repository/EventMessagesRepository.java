//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventMessagesRepository.java                //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.EventMessages;

@Repository
public interface EventMessagesRepository extends GenericRepository<EventMessages> {

}
