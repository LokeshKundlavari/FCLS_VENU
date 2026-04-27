//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BlockedSettingRepository			          //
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

import com.finexcore.fcls.usc.data.entity.BlockedSetting;

public interface BlockedSettingRepository extends GenericRepository<BlockedSetting> {
		
	BlockedSetting findByParameterTypeAndParameter(String parameterType, String parameter);
	
	List<BlockedSetting> findByIsActive(String isActive);
	
	BlockedSetting findByParameterTypeAndParameterAndIsActive(String parameterType, String parameter,String value);

}
