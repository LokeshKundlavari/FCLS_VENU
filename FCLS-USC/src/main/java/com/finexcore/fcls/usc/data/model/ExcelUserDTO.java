package com.finexcore.fcls.usc.data.model;

import java.util.List;

import lombok.Data;

@Data
public class ExcelUserDTO {
	
	private String userRid;
	private String bankRid;
	private List<String> timeRegionRids;
	private List<String> branchRids;
	private List<String> processingUnitRids;
	private List<String> departmentRids;
	private List<String> subDepartmentRids;
	private List<String> userRoleRids;
	private List<String> teamRids;
}