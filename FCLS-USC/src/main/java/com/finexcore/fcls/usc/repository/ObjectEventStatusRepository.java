//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ObjectEventStatus.java                      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 06June2024           						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.ObjectEventStatus;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectEventStatusRepository extends GenericRepository<ObjectEventStatus> {

    boolean existsByModuleCodeAndSubModuleCodeAndObjectSubStatusCodeAndEventMainStatusAndEventSubStatus(
            String moduleCode, String subModuleCode, String objectSubStatusCode, String eventMainStatus, String eventSubStatus);

    boolean existsByEventSubStatus(String eventSubStatus);
}