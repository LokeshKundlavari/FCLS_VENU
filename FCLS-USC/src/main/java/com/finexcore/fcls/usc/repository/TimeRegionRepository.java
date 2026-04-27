//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TimeRegionRepository						  //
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
import com.finexcore.fcls.usc.data.entity.TimeRegion;

public interface TimeRegionRepository extends GenericRepository<TimeRegion>{
	
	TimeRegion findByTimeRegionCodeAndBankRid(String timeRegionCode, Bank bankRid);
	TimeRegion findByTimeRegionRid(String timeRegionRid);
	List<TimeRegion> findByBankRid(Bank bank);
	List<TimeRegion> findByBankRidAndIsActive(Bank bank,String value);
	List<TimeRegion> findByIsActive(String value);

}
