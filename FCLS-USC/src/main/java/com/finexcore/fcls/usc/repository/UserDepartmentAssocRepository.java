//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserDepartmentAssocRepository				  //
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
import com.finexcore.fcls.usc.data.entity.UserDepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface UserDepartmentAssocRepository extends GenericRepository<UserDepartmentAssoc> {

	UserDepartmentAssoc findByUserRidAndDepartmentRid(UsersEntity user, Department department);

	List<UserDepartmentAssoc> findByUserRid(UsersEntity user);

	List<UserDepartmentAssoc> findByDepartmentRid(Department department);

	UserDepartmentAssoc findByUserRidAndIsMainDepartment(UsersEntity user, String value);

}
