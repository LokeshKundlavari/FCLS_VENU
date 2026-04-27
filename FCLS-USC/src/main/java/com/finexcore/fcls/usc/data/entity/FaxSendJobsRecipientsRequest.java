//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FaxSendJobsRecipientsRequest.java           //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 19Sept2024                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class FaxSendJobsRecipientsRequest {

    @Schema(description = "Name of the recipient", example = "user123")
    private String Name;

    @Schema(description = "Recipient's fax number", example = "026112021")
    private String Destination;

}
