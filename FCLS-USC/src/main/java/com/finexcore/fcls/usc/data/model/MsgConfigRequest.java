/**
 * Author: Charm
 * Date: July2023
 *
 */
package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class MsgConfigRequest {
		
	@JsonProperty("params")
	private List<MsgConfigParam> params;

}
