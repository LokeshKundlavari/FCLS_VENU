//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StatusResp.java                             //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 12Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Standard status response                    //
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
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class StatusResp {
	
	@JsonProperty("success")
	@Schema(name = "success", description = "Is successful true/false", example = "true")
	@NotNull
	private boolean success;
	
	@JsonProperty("status")
	@Schema(name = "status", description = "Status Description [SUCCESS, FAIL, ERROR, WARNING, INFO]", minLength = 3, maxLength = 20, example = "SUCCESS")
	@NotNull
	private String status;
	
	@JsonProperty("message")
	@Schema(name = "message", description = "Status Message", minLength = 3, maxLength = 20, example = "Fails in Validation.")
	@Nullable
	private String message;

	@JsonProperty("errors")
	@Schema(name = "errors", description = "Error details")
	@Nullable
	private List<StatusRespError> errors;

}
