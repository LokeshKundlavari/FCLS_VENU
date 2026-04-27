//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserSettingRepository						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.UserSetting;

public interface UserSettingRepository extends GenericRepository<UserSetting> {

	UserSetting findByIsActive(String isActive);

}
