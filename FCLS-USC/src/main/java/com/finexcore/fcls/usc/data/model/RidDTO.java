package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class RidDTO {

	private List<String> rids=new ArrayList<>();
	private String filterType="ALL";

}
