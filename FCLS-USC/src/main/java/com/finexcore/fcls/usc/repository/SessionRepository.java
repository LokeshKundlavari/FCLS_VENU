//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SessionRepository							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.Session;

public interface SessionRepository extends GenericRepository<Session> {
	
	Session findByUserRidAndIsActive(String userRid,String value);

}
