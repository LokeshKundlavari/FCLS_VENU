/**
 * Author: Charm
 * Date: Sept2023
 *
 */
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
@Builder
public class RegisterUserResp {

	@JsonProperty("status")
	@Schema(name = "status", description = "status of Registration", minLength = 1, maxLength = 36, example = "success")
	private String status;

	@JsonProperty("message")
	@Schema(name = "message", description = "message of Registration Status", minLength = 1, maxLength = 36, example = "User Created")
	private String message;
}
