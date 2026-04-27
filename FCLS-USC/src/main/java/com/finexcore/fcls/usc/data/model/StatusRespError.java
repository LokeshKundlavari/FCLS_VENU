//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : StatusRespError.java                        //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 12Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Building the standard error response        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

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
public class StatusRespError {

	@JsonProperty("msgCodeId")
	@Schema(name = "msgCodeId", description = "Status Message Code", example = "MSG00001")
	@NotNull
	private String msgCodeId;

	@JsonProperty("msgType")
	@Schema(name = "msgType", description = "Status Message Type", example = "WARN")
	@NotNull
	private String msgType;

	@JsonProperty("msgDisplay")
	@Schema(name = "msgDisplay", description = "Status Message Display", example = "Incorrect date format")
	@Nullable
	private String msgDisplay;

}
