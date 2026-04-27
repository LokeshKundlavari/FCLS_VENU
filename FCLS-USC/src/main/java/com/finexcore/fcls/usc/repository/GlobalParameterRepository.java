//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : GlobalParameterRepository					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.GlobalParameter;

public interface GlobalParameterRepository extends GenericRepository<GlobalParameter> {

	GlobalParameter findByModuleRidAndParameterCode(String moduleRid, String parameterCode);

}
