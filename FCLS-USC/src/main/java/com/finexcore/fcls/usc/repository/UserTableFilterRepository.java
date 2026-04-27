//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTableFilterRepository					  //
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

import com.finexcore.fcls.usc.data.entity.UserTableFilter;

public interface UserTableFilterRepository extends GenericRepository<UserTableFilter> {

	boolean existsBySubModuleRidAndUserRidAndFilterCodeAndIsActive(String subModuleRid,String userRid,String filterCode,String isActive);
	UserTableFilter findBySubModuleRidAndUserRidAndIsActiveAndIsDefault(String subModuleRid,String userRid,String value,String value1);
	boolean existsByUserTableFilterRid(String userTableFilterRid);
	
	
	List<UserTableFilter> findBySubModuleRidAndUserRidAndIsActive(String subModuleRid,String userRid,String isActive);
	List<UserTableFilter> findBySubModuleRidAndUserRidAndIsFavouriteAndIsActive(String subModuleRid,String userRid,String value,String isActive);
	List<UserTableFilter> findBySubModuleRidAndFilterCategoryAndIsActive(String subModuleRid,String filterCategory,String isActive);
	
	
	
	
	
	
}
