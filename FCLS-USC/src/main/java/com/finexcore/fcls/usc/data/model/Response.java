//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Response.java                               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 12Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : The standard response for FCLS platform.     //
//										  Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class Response {
	
	@JsonProperty("statusResponse")
	@Schema(name = "statusResponse", description = "Status Response details")
	@NotNull
	private StatusResp statusResponse;
	
	@JsonProperty("content")
	@Schema(name = "content", description = "Data")
	@Nullable
	private List<Object> content;

}
