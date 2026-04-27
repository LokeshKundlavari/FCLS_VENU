//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SubdepartmentUserRoleAssocRepository		  //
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
import com.finexcore.fcls.usc.data.entity.SubdepartmentUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;

public interface SubdepartmentUserRoleAssocRepository extends GenericRepository<SubdepartmentUserRoleAssoc> {

	SubdepartmentUserRoleAssoc findBySubDepartmentRidAndUserRoleRid(SubDepartment subDepartment, UserRole userRole);

	List<SubdepartmentUserRoleAssoc> findBySubDepartmentRid(SubDepartment subDepartment);

	List<SubdepartmentUserRoleAssoc> findByUserRoleRid(UserRole userRole);

	SubdepartmentUserRoleAssoc findBySubDepartmentRidAndIsMainUserRole(SubDepartment subDepartment, String value);

}
