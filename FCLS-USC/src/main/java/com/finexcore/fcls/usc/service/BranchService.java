//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchService				                  //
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

public interface BranchService {

	Response validateBranch(Object branch);

	Response createBranch(Object branch);

	Response activateOrInactivateBranch(Object branch);

	Response getBranchesBasedOnTimeRegions(Object object);

	Response getAllBranches(Object branch);

	Response getBranchesBasedOnBank(Object bankRids);

	Response getBranchInquireData(Object branchRid);

	Response getFilteredBranches(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

}
