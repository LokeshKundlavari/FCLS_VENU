//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserSubdepartmentAssocRepository			  //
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
import com.finexcore.fcls.usc.data.entity.UserSubdepartmentAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface UserSubdepartmentAssocRepository extends GenericRepository<UserSubdepartmentAssoc> {

	UserSubdepartmentAssoc findByUserRidAndSubDepartmentRid(UsersEntity user, SubDepartment subDepartment);

	List<UserSubdepartmentAssoc> findByUserRid(UsersEntity user);

	List<UserSubdepartmentAssoc> findBySubDepartmentRid(SubDepartment subDepartment);

	UserSubdepartmentAssoc findByUserRidAndIsMainSubDepartment(UsersEntity user, String value);

}
