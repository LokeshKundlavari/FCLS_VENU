package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;

import lombok.Data;

@Data
public class DepartmentInquireDTO {

	private Department department;
	 
	private List<AssociationActiveDTO<Branch>> branches = new ArrayList<>(); // isActive

}
