//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TeamDepartmentAssocService				  //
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

public interface TeamDepartmentAssocService {

	Response createTeamDepartmentAssociations(Object object);

	Response getTeamsBasedOnDepartmentRids(Object object);

	Response getDepartmentsBasedOnTeamRids(Object object);

	Response deleteTeamDepartmentAssocRids(Object object);

}
