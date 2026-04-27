//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubdepartmentUserRoleAssocService			  //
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

public interface SubdepartmentUserRoleAssocService {

	Response createSubDepartmentUserRoleAssociations(
			Object subDepartmentUserRoleAssocs);

	Response markAsMainUserRole(Object subDepartmentUserRoleRid);

//	Response markOrUnmarkAsBehalfOfUserRole(String subDepartmentUserRoleRid, String actType);

	Response getSubDepartmentsBasedOnUserRoleRids(Object object);

	Response getUserRolesBasedOnSubDepartmentRids(Object object);

	Response deleteSubDepartmentUserRoleAssociations(Object object);

}
