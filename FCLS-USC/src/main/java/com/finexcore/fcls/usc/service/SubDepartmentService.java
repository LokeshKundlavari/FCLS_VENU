//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubDepartmentService						  //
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

public interface SubDepartmentService {

	Response createSubDepartment(Object subDepartment);

	Response validateSubDepartment(Object subDepartment);

	Response getAllSubDepartments(Object filterType);

	Response activateOrInactivateSubdepartment(Object subDepartmentObject);

	Response getSubdepartmentInquireData(Object object);

	Response getFilteredSubdepartments(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);
	
	Response createSubDepartmentBasedOnDTO(Object object);
}
