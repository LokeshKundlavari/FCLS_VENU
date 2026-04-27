//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentSubdepartmentAssocService		  //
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

public interface DepartmentSubdepartmentAssocService {

	Response createDepartmentSubDepartmentAssociation(Object departmentSubdepartmentAssoc);

	Response activateInactivateDeptSubDeptAssociation(Object departmentSubdepartmentReq);

	Response getDepartmentsBasedOnSubDepartmentRids(Object subDepartmentRids);

	Response getSubDepartmentsBasedOnDepartmentRids(Object departmentRids);

}
