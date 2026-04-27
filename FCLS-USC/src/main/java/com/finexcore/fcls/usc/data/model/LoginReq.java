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
public class LoginReq {

	@JsonProperty("userId")
	@Schema(name = "userId", description = "username of user", minLength = 1, maxLength = 36, example = "user1")
	private String userId;

	@JsonProperty("password")
	@Schema(name = "password", description = "password of user", minLength = 1, maxLength = 100, example = "pass1")
	private String password;

	@JsonProperty("token")
	@Schema(name = "token", description = "token for sso user", minLength = 1, maxLength = 100, example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibm")
	private String token;

	@JsonProperty("isUiUser")
	@Schema(name = "isUiUser", description = "UI user status", minLength = 1, maxLength = 1, example = "Y")
	private String isUiUser="N";
	
	private String country;
	
	private String location;
	
	private String ip;

}
