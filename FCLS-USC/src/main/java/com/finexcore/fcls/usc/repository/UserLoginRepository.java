//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserLoginRepository						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.UserLoginEntity;

@Repository
public interface UserLoginRepository extends GenericRepository<UserLoginEntity> {

	List<UserLoginEntity> findByUserRid(String userId);

	UserLoginEntity findFirstByUserRidOrderBySuccessLoginDateDesc(String userRid);

	int countByUserRidAndFailedLoginDateGreaterThan(String userRid, LocalDateTime successLoginDate);

}
