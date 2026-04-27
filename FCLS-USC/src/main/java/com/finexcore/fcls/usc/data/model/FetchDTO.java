package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class FetchDTO {

	private List<String> timeRegionRids = new ArrayList<>();
	private List<String> branchRids= new ArrayList<>();
	private List<String> departmentRids= new ArrayList<>();
	private List<String> subDepartmentRids= new ArrayList<>();
	private String filterType="ALL";

}
