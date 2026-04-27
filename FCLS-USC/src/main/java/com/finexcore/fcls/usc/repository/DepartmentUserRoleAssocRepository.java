//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DepartmentUserRoleAssocRepository			  //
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

import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.DepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;

public interface DepartmentUserRoleAssocRepository extends GenericRepository<DepartmentUserRoleAssoc>{
	
	DepartmentUserRoleAssoc findByDepartmentRidAndUserRoleRid(Department department, UserRole userRole);

	List<DepartmentUserRoleAssoc> findByDepartmentRid(Department department);

	List<DepartmentUserRoleAssoc> findByUserRoleRid(UserRole userRole);

	DepartmentUserRoleAssoc findByDepartmentRidAndIsMainUserRole(Department department, String value);
}
