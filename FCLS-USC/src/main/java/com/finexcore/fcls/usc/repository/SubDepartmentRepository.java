//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubDepartmentRepository					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.SubDepartment;

public interface SubDepartmentRepository extends GenericRepository<SubDepartment>{

	SubDepartment findBySubDepartmentCode(String subDepartmentCode);
	List<SubDepartment> findByIsActive(String value);
}
