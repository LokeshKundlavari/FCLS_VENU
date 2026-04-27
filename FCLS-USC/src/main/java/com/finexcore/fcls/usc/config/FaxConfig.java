//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FclsUtilitiesServiceImpl.java               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15June2024         						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Config                                      //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class FaxConfig {

    @Value("${fax.url}")
    private String url;

    @Value("${fax.url.attachments}")
    private String urlAttachments;

    @Value("${fax.url.send}")
    private String urlSendJobs;

    @Value("${fax.resp.error.key.word}")
    private String respErrorKeyWord;

    @Value("${client.fax.faxNumber}")
    private String faxNumber;

    @Value("${client.fax.attachment.path}")
    private String attachmentPath;

    @Value("${client.fax.authorization.enable}")
    private String authorizationEnable;

    @Value("${client.fax.username}")
    private String userName;

    @Value("${client.fax.password}")
    private String password;

//    @Value("${client.fax.source.path}")
//    private String fileSourcePath;

}
