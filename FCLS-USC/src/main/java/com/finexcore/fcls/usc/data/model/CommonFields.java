//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : CommonFields.java                 		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 08Feb2024            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class CommonFields {

	private String msgId;
	private String msg;
	private String userRid;

	@Nullable
	@JsonProperty("userId")
	@Schema(name = "userId", description = "User Id for Audit Record", example = "USER1")
	private String userId;
	
	@Nullable
	@JsonProperty("suppressWarnings")
	@Schema(name = "suppressWarnings", description = "Suppress Warnings [Y, N]", example = "Y")
	private String suppressWarnings;

}
