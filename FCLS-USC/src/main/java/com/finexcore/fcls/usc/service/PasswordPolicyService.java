//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : PasswordPolicyService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface PasswordPolicyService {

	Response createPasswordPolicy(Object passwordPolicy);

	Response fetchActivePasswordPolicy();

	Response activateOrInactivatePasswordPolicy(Object passwordPolicyReq);

	Response createGeneralSetting(Object object);

	Response getGeneralSettingEnquireData(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);
}
