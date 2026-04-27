//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserBranchAssocService					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface UserBranchAssocService {
	
	Response createUserBranchAssociation(Object object);
	Response getBranchesByUserRid(Object object);
	Response getUsersByBranchRid(Object object);
	Response markAsUserMainBranch(Object object);
//	Response markOrUnmarkAsUserBehalfOfBranch(String userBranchAssocRid , String actType);
	Response deleteUserBranchAssociations(Object object);

}
