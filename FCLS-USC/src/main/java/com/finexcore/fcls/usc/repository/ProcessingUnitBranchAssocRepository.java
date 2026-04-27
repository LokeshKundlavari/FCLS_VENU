//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ProcessingUnitBranchAssocRepository		  //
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
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.ProcessingUnitBranchAssoc;

public interface ProcessingUnitBranchAssocRepository extends GenericRepository<ProcessingUnitBranchAssoc> {
	
	List<ProcessingUnitBranchAssoc> findByBranchRid(Branch branchRid);
	List<ProcessingUnitBranchAssoc> findByProcessingUnitRid(ProcessingUnit processingUnitRid);
	ProcessingUnitBranchAssoc findByBranchRidAndProcessingUnitRid(Branch branchRid, ProcessingUnit processingUnitRid);
}
