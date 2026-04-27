//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ReferenceHistoryRepository				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.ReferenceHistoryEntity;

public interface ReferenceHistoryRepository extends GenericRepository<ReferenceHistoryEntity> {
	ReferenceHistoryEntity findByRidReferenceAndIsUsed(String  ridReference, String isUsed);
}
