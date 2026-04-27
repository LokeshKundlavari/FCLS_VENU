//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserDepartmentAssocService				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface UserDepartmentAssocService {

	Response createUserDepartmentAssociations(Object object);

	Response markAsUserMainDepartment(Object object);

//	Response markOrUnmarkAsUserBehalfOfDepartment(String userDepartmentRid, String actType);

	Response getDepartmentsBasedOnUserRids(Object object);

	Response getUsersBasedOnDepartmentRids(Object object);

	Response deleteUserDepartmentAssociations(Object object);

}
