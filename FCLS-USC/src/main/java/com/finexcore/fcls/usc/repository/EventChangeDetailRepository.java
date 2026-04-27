//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventChangeDetailRepository				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 22 May 2024          						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.EventChangeDetail;

public interface EventChangeDetailRepository extends GenericRepository<EventChangeDetail> {
	
	EventChangeDetail findByEventHeaderRid(String eventHeaderRid);

}
