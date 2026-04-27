//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserService								  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import org.springframework.data.jpa.domain.Specification;

import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.LoginReq;
import com.finexcore.fcls.usc.data.model.LoginResp;
import com.finexcore.fcls.usc.data.model.ResetPasswordReqDTO;
import com.finexcore.fcls.usc.data.model.Response;

public interface UserService {

//	Response createUser(RegisterReqDTO registerReqDTO);

//	List<UsersEntity> filterData(List<Filter> filters);

	Response login(Object object);

	Response generateOTP(Object object);

	Response verifyOTP(Object object);

	Response validateUser(LoginReq loginReq, UsersEntity user);

	Response resetPassword(Object object);

	Response forgotPassword(Object object);

	Response changePassword(Object object);

	Response validatePasswordHistory(ResetPasswordReqDTO resetPasswordReqDTO);

	Response checkPasswordPolicies(Object object);

	Response generatePassword();

	Response fetchUsers(String filterType);

	LoginResp loginExternalLdap(Object object);

	Response activateOrInactivateUser(String userRid, String actType);

	Response lockOrUnlcokUser(String userRid, String lockType);

	Response InactivateUsersBasedOnMaxInactiveAge();

	Response validateUser(Object object);

	Response createUser(Object object);

	Response getAllManagers();

	Response getUserInquireData(Object object);

	Response getFilteredUsers(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response updateBusinessObjectStatus(Object object);

	Response createUserBasedOnDTO(Object object);

	Response searchUsers(Object req);

	Specification<UsersEntity> search(String keyword);

	Response passwordDispatch(Object object);

}
