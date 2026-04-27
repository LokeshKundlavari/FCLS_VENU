//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LoggingRepository							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.Logging;

public interface LoggingRepository extends GenericRepository<Logging>{
	Logging findByModuleRid(String moduleRid);
	Logging findByModuleRidAndActive(String moduleRid,String active);
	List<Logging> findByActive(String isActive);

}	
