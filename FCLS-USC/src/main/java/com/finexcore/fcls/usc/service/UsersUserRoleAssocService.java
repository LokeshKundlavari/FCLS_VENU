//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UsersUserRoleAssocService					  //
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

public interface UsersUserRoleAssocService {

	Response createUsersUserRole(Object object);

	Response getAllUserRolesofUsers(Object object);

	Response getAllUsersOfUserRoles(Object object);

	Response markAsMainUserRole(Object object);

//	Response markAsSecondUserRole(String usersUserRoleRid, String actType);

	Response deleteUsersUserRoleAssociations(Object object);

	Response getUserRolesBasedOnDTO(Object object);
	
	Response getUserRolesOfUser(Object object);

}
