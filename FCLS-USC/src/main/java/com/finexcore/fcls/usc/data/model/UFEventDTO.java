package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class UFEventDTO {

	private String userFunctionRid;
	private String moduleRid;
	private String subModuleRid;
	private String functionCode;
	private String  functionName;
	private String functionDescription;
	private String functionType;
	private String parentFunctionRid;
	private String isParent;
	private List<UFButtonDTO> buttons = new ArrayList<>();
	private List<UFButtonDTO> frames = new ArrayList<>();
	private List<UFButtonDTO> tabs = new ArrayList<>();
	private List<UFButtonDTO> screens = new ArrayList<>();
}
