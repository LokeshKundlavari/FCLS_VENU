//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : SharedFilterRepository					  //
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

import com.finexcore.fcls.usc.data.entity.SharedFilter;

public interface SharedFilterRepository extends GenericRepository<SharedFilter> {
	
	boolean existsByUserTableFilterRidAndSharedUserRid(String userTableFilterRid,String sharedUserRid);
	SharedFilter findByUserTableFilterRidAndSharedUserRid(String userTableFilterRid,String sharedUserRid);
	List<SharedFilter> findBySharedUserRid(String sharedUserRid);
	
	List<SharedFilter> findByUserTableFilterRid(String userTableFilterRid);

}
