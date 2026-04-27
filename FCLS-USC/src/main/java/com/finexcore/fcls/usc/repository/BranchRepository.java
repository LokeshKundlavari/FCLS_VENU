//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BranchRepository			                  //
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
import com.finexcore.fcls.usc.data.entity.TimeRegion;

public interface BranchRepository extends GenericRepository<Branch>{
	
	Branch findByBranchCodeAndTimeRegionRid(String branchCode, TimeRegion timeRegionRid);
	Branch findByTimeRegionRidAndIsActiveAndIsMainBranch(TimeRegion timeRegionRid, String isActive, String isMainBranch);
	List<Branch> findByTimeRegionRid(TimeRegion timeRegionRid);
	
	List<Branch> findByIsActive(String value);
	List<Branch> findByBankRid(String bankRid);
	
		Branch findByBranchCodeAndBankRid(String branchCode, String bankRid);
}
