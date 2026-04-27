//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : NoticeHeaderService						  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                	          //
//		Written on                      : 18 June 2024                                //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.finexcore.fcls.usc.data.model.Response;

public interface NoticeHeaderService {

	Response checkPreAdiveEligibility(Object object);

	Response createPreAdvice(Object object);

	Response compareNotices(Object object);

	Response storeNoticePDFs(List<MultipartFile> files);

	Response loadEventOutputs(Object object);

	Response executeApprovalChanges(Object object);

	Response noticeDispatcher(Object object);

	Response loadUnsubmittedData(Object object);

	Response resendNotice(Object object);

	Response fetchContactDetails(Object object);

	Response forwardNotice(Object object);
	
	Response abortPreAdvice(Object object);
	
	Response getNoticeEmailDeliveryData(Object object);
	
	Response loadEventsBasedOnStatus(Object object);
	
	Response updateEventHeadersInNoticeDelivery();
	
	Response createConsolidation(Object object);
	
	Response updateConsolidation(Object object);
	
//	Response getLoanBusinessObjectDashBoardData(Object object);
	
	Response getLoanSubModuleDashBoardData(Object object);
	
//	Response getQueueStatistics(Object object);
	
	Response getQueueStatistics(Object object);
	
	Response getQueueDashBoardData(Object object);
	
	Response getQueueDashBoardDataBasedOnStatus(Object object);
	
}
