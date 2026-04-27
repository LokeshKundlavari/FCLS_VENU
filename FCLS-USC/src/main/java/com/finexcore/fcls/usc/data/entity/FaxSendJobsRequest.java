//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FaxSendJobsRequest.java                     //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 19Sept2024                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import lombok.Data;

import java.util.List;

@Data
public class FaxSendJobsRequest {

    private List<String> AttachmentUrls;

    private List<FaxSendJobsRecipientsRequest> Recipients;

}
