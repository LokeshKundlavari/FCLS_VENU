//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EmailTemplateService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Nandini Vaddevalli                          //
//		Written on                      : 18 June 2024                                //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import java.io.File;
import java.util.Map;

import com.finexcore.fcls.usc.data.entity.Audit;
import com.finexcore.fcls.usc.data.model.Response;

public interface EmailTemplateService {

	Response createEmailTemplate(Object object);

	void sendMailAttachment(File pdfFile, String password, Map<String, Object> loanIqDataMap,
			String noticeDetailRid, Audit auditObject,String isResend,String forwardEmails,String isForward,String consolidate);

}
