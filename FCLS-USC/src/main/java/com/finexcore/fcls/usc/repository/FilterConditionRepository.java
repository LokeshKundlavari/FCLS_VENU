//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FilterConditionRepository					  //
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

import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;

public interface FilterConditionRepository extends GenericRepository<FilterCondition> {
	
	List<FilterCondition> findByUserTableFilterRid(UserTableFilter userTableFilter);

}
