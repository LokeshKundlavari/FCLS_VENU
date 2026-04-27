package com.finexcore.fcls.usc.data.model;

import lombok.Data;

@Data
public class UFButtonDTO {
	
	private String userFunctionRid;
	private String functionCode;
	private String functionName;
	private String functionDescription;
	private String functionType;
	private String parentFunctionRid;
	private String isParent;

}
