package com.finexcore.fcls.usc.data.model;

import java.util.List;

import lombok.Data;

@Data
public class UFEventStepDTO {

	private String userFunctionRid;
	private String moduleRid;
	private String subModuleRid;
	private String eventRid;
	private String functionCode;
	private String functionName;
	private String functionDescription;
	private String functionType;
	private String parentFunctionRid;
	private String isParent;
	private List<UFButtonDTO> buttons;
	private List<UFButtonDTO> frames;
	private List<UFButtonDTO> tabs;
	private List<UFButtonDTO> screens;

}
