//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserBranchAssocRepository					  //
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
import com.finexcore.fcls.usc.data.entity.UserBranchAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface UserBranchAssocRepository extends GenericRepository<UserBranchAssoc>{
	UserBranchAssoc findByUserRidAndBranchRid(UsersEntity userRid, Branch branchRid);
	UserBranchAssoc findByUserRidAndIsMainBranch(UsersEntity userRid, String isMainBranch);
	List<UserBranchAssoc> findByUserRid(UsersEntity user);

	UserBranchAssoc findOneByUserRid(UsersEntity userRid);


	List<UserBranchAssoc> findByBranchRid(Branch branch);
}
