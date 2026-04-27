//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UsersUserRoleAssocRepository				  //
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

import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.entity.UsersUserRoleAssoc;

public interface UsersUserRoleAssocRepository extends GenericRepository<UsersUserRoleAssoc> {
	
	List<UsersUserRoleAssoc> findByUserRoleRid(UserRole userRole);
	List<UsersUserRoleAssoc> findByUserRid(UsersEntity usersEntity);
	UsersUserRoleAssoc findByUserRidAndUserRoleRid(UsersEntity user,UserRole userRole);
	UsersUserRoleAssoc findByUserRidAndIsMainUserRole(UsersEntity user,String value);

}
