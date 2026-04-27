//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ProcessingUnitRepository					  //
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

import com.finexcore.fcls.usc.data.entity.Bank;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;

public interface ProcessingUnitRepository extends GenericRepository<ProcessingUnit> {
	
	List<ProcessingUnit> findByBankRid (Bank bankRid);

	ProcessingUnit findByBankRidAndIsMainProcessingUnit(Bank bankRid, String value);
	
	ProcessingUnit findByBankRidAndProcessingUnitCode(Bank bank,String processingUnitCode);
	
	List<ProcessingUnit> findByIsActive(String status);
}

