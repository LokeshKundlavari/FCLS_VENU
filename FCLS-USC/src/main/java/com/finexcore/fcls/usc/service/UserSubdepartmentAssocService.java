//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserSubdepartmentAssocService				  //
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

public interface UserSubdepartmentAssocService {

	Response createUserSubdepartmentAssociations(Object object);

	Response markAsUserMainSubdepartment(Object object);

//	Response markOrUnmarkAsUserBehalfOfSubdepartment(String userSubdepartmentRid, String actType);

	Response getSubdepartmentsBasedOnUserRids(Object object);

	Response  getUsersBasedOnSubdepartmentRids(Object object);

	Response deleteUserSubdepartmentAssociations(Object object);
}