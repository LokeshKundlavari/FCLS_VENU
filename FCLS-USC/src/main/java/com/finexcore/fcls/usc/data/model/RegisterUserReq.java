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
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class RegisterUserReq {

	@JsonProperty("firstName")
	@Schema(name = "firstName", description = "firstname of user", minLength = 1, maxLength = 36, example = "firstname")
	private String firstName;

	@JsonProperty("lastName")
	@Schema(name = "lastName", description = "lastname of user", minLength = 1, maxLength = 100, example = "lastname")
	private String lastName;

	@JsonProperty("userId")
	@Schema(name = "userId", description = "userId of user", minLength = 1, maxLength = 36, example = "user1")
	private String userId;

	@JsonProperty("password")
	@Schema(name = "password", description = "password of user", minLength = 1, maxLength = 100, example = "pass1")
	private String password;

	@JsonProperty("isUiUser")
	@Schema(name = "isUiUser", description = "UI user status", minLength = 1, maxLength = 100, example = "Y")
	private String isUiUser;
}
