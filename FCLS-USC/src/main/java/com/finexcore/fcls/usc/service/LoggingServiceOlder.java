//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LoggingServiceOlder                         //

//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : August2023                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Message Config Service to perform the logic //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.ServiceRequestResponseEntity;
import com.finexcore.fcls.usc.data.entity.UserLoginEntity;
import com.finexcore.fcls.usc.repository.ServiceRequestResponseRepository;
import com.finexcore.fcls.usc.repository.UserLoginRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class LoggingServiceOlder {

	private final UserLoginRepository userLoginRepository;
	private final ServiceRequestResponseRepository serviceRequestResponseRepository;

	public void saveUserLogin(UserLoginEntity userLogin) {
		userLoginRepository.save(userLogin);
	}

	public void saveServiceLogging(ServiceRequestResponseEntity serviceRequestResponse) {
		serviceRequestResponseRepository.save(serviceRequestResponse);
	}
}