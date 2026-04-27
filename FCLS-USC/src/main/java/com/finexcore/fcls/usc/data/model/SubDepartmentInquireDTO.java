package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.SubDepartment;

import lombok.Data;

@Data
public class SubDepartmentInquireDTO {

	private SubDepartment subDepartment;

	private List<AssociationActiveDTO<Department>> departments = new ArrayList<>(); // isActive

}
