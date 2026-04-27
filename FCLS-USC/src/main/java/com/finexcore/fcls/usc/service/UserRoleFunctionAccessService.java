//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserRoleFunctionAccessService				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.UserRoleFunctionAccess;
import com.finexcore.fcls.usc.data.model.Response;

public interface UserRoleFunctionAccessService {

	Response createUserRoleFunctionAcess(UserRoleFunctionAccess userRoleFunctionAccess);

	Response addAccessRights(Object object);

	Response getAccessRightsOfUserRoleWhileLogin(Object object);

	Response getAccessRightsOfUserRoleWhileAssigning(Object rawObject);

	Response getRidsOfUserFunctionsWithAccessRights(Object req);
	
	Response mockLogin(Object req);

}