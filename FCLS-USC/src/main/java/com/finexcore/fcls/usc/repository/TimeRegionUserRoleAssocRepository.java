//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : TimeRegionUserRoleAssocRepository			  //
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
import com.finexcore.fcls.usc.data.entity.TimeRegionUserRoleAssoc;
import com.finexcore.fcls.usc.data.entity.UserRole;

public interface TimeRegionUserRoleAssocRepository extends GenericRepository<TimeRegionUserRoleAssoc> {

	TimeRegionUserRoleAssoc findByTimeRegionRidAndUserRoleRid(TimeRegion timeRegion, UserRole userRole);

	List<TimeRegionUserRoleAssoc> findByTimeRegionRid(TimeRegion timeRegion);

	List<TimeRegionUserRoleAssoc> findByUserRoleRid(UserRole userRole);

}
