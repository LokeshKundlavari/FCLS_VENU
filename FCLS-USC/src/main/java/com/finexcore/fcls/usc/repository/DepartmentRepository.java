//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentRepository					      //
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

import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.Department;

public interface DepartmentRepository extends GenericRepository<Department> {

	Department findByBankRidAndDepartmentCode(Bank bankRid, String departmentCode);

	Department findByDepartmentRid(String departmentRid);

	List<Department> findByBankRid(Bank bank);

	List<Department> findByIsActive(String value);
	
		Department findByDepartmentCode (String departmentCode);
}
