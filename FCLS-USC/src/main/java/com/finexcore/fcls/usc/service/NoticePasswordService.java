//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : NoticePasswordService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                	          //
//		Written on                      : 18 June 2024                                //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import java.util.Map;

import com.finexcore.fcls.usc.data.model.Response;

public interface NoticePasswordService {

	String generateNoticePassword(Map<String, Object> data);

	Response createNoticePassword(Object noticePassword);

	Response validateNoticePassword(Object noticePassword);

}
