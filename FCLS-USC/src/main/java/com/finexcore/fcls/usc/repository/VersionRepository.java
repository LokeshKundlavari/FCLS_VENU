//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : VersionRepository							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Raudha Ahmed	                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.Version;

public interface VersionRepository extends GenericRepository<Version> {
	
	Version findByVersion(String version);

}
