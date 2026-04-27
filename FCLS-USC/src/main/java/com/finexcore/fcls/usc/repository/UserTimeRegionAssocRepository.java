//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTimeRegionAssocRepository				  //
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

import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserTimeRegionAssoc;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

public interface UserTimeRegionAssocRepository extends GenericRepository<UserTimeRegionAssoc> {

	UserTimeRegionAssoc findByUserRidAndTimeRegionRid(UsersEntity user, TimeRegion timeRegion);

	List<UserTimeRegionAssoc> findByUserRid(UsersEntity user);

	List<UserTimeRegionAssoc> findByTimeRegionRid(TimeRegion timeRegion);

	UserTimeRegionAssoc findByUserRidAndIsMainTimeRegion(UsersEntity user, String value);

}
