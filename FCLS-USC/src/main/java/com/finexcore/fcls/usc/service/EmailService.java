//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EmailService								  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import java.util.List;
import java.util.Map;

public interface EmailService {
	
	String sendMultipleEmails(Map<String, Object> model,String templateName,List<String> toEmails,List<String> bccEmails,String subject);
	String sendMail(Map<String, Object> model,String templateName,String toEmail,String subject);

}
