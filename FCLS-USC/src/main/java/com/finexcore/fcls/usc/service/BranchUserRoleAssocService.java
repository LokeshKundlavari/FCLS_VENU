//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchUserRoleAssocService				  //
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

public interface BranchUserRoleAssocService {
	Response createBranchUserRoleAssociation(Object branchUserRoleAssocs);

	Response markAsMainUserRole(Object branchUserRoleAssociationRid);

//	Response markAsSecondUserRole(String branchUserRoleAssociationRid, String actType);

	Response getAllUserRolesByBranch(Object branchRids);

	Response getAllBranchesOfUserRole(Object userRoleRids);

	Response deleteBranchUserRoleAssociations(Object branchUserRoleAssocs);
}
