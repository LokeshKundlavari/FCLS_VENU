//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApplicationVersionRepository                //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.ApplicationVersion;

public interface ApplicationVersionRepository extends GenericRepository<ApplicationVersion> {
	
	ApplicationVersion findByIsCurrentVersion(String currentVersion);

}
