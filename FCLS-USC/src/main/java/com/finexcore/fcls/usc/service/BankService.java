//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BankService            				      //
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

public interface BankService {

	Response createBank(Object bank);

	Response validateBank(Object bank);

	Response getAllBanks();

	Response getBankInquireData(Object bankRid);

	Response getFilteredBanks(Object object);

	Response initiateUpdate(Object object);

	Response completeUpdate(Object object);

	Response compareObjects(Object object);

	Response getMessages(Object object);

	Response updateBusinessObjectStatus(Object object);

}
