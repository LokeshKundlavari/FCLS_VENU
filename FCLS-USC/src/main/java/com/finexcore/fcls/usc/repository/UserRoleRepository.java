//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserRoleRepository						  //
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
import java.util.Optional;

import com.finexcore.fcls.usc.data.entity.UserRole;

public interface UserRoleRepository extends GenericRepository<UserRole> {
	
	UserRole findByUserRoleId(String userRoleId);
	List<UserRole> findByIsActive(String value);
	Optional<UserRole> findByIdAndIsActive(String userRoleRid, String isActive);

}
