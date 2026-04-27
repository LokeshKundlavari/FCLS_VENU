//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentService							  //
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

public interface DepartmentService {

	Response validateDepartment(Object department);

	Response createDepartment(Object department);

	Response activateInactivateDepartment(Object departmentReq);

	Response getAllDepartmentsByBankRid(Object bankRids);

	Response getAllDepartments(Object department);

	Response getDepartmentInquireData(Object departmentRid);

	Response getFilteredDepartments(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response createDepartmentBasedOnDTO(Object object);

	Response updateBusinessObjectStatus(Object object);

}
