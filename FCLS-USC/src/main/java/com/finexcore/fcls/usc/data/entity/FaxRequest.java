//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FclsUtilitiesService.java                   //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15June2024                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class FaxRequest {


//    @Schema(description = "Name of the sender", example = "user123")
//    private String senderName;

    @Schema(description = "Name of the recipient", example = "user123")
    private String recipientName;

    @Schema(description = "Recipient's fax number", example = "026112021")
    private String recipientFaxNumber;

//    @Schema(description = "Email of the recipient", example = "atif.khan@bankfab.com")
//    private String recipientEmail;

//    @Schema(description = "Text for the body of the fax", example = "This is the body text of the fax.")
//    private String bodyText;
//
//    @Schema(description = "Text for the cover page of the fax", example = "This is the cover text of the fax.")
//    private String coverText;

    @Schema(description = "List of attachments", example = "[\"attachment1.pdf\", \"attachment2.docx\"]")
    private List<String> attachments;

}
