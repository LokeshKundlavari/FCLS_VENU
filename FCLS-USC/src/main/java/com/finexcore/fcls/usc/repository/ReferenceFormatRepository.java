//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ReferenceFormatRepository					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.ReferenceFormatEntity;

@Repository
public interface ReferenceFormatRepository extends GenericRepository<ReferenceFormatEntity> {
	ReferenceFormatEntity findByReferenceFormat(String ridReferenceFormat);
	ReferenceFormatEntity findByRidModuleAndRidSubModuleAndActive(String ridModule,String ridSubModule, String active);
}
