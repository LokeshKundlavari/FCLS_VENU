//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserOTPRepository							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.UserOTPEntity;

@Repository
public interface UserOTPRepository extends GenericRepository<UserOTPEntity> {

//    Optional<UserOTPEntity> findByUserRidAndOtpStatus(String userId, String otpStatus);
//    Optional<UserOTPEntity> findByUserRidAndOptCode(String userId, String otpCode);

	UserOTPEntity findByUserRidAndOtpStatus(String userRid, String otpStatus);

	UserOTPEntity findByUserRidAndOtpCodeAndOtpStatus(String userRid, String otpCode, String otpStatus);

}
