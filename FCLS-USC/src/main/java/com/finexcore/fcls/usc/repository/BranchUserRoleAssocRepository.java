//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchUserRoleAssocRepository			      //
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

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.BranchUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;

public interface BranchUserRoleAssocRepository extends GenericRepository<BranchUserRoleAssoc>{
	BranchUserRoleAssoc findByUserRoleRidAndBranchRid(UserRole userRoleRidddd, Branch branchRid);

	List<BranchUserRoleAssoc> findByUserRoleRid(UserRole userRoleRid);

	List<BranchUserRoleAssoc> findByBranchRid(Branch branchRid);

	BranchUserRoleAssoc findByBranchRidAndIsMainUserRole(Branch branchRid, String value);
}
