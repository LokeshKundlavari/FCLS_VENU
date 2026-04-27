//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StepsRepository.java                        //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 06June2024           						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.Steps;
import org.springframework.stereotype.Repository;

@Repository
public interface StepsRepository extends GenericRepository<Steps> {

    Steps findByStepCode(String stepCode);

    boolean existsByStepCode(String stepCode);

    boolean existsByStepName(String stepName);
}