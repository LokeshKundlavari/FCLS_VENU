package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

import lombok.Data;

@Data
public class TeamInquireDTO {

	private Team team;
	private List<TimeRegion> timeRegions=new ArrayList<>();
	private List<Branch> branches=new ArrayList<>();
	private List<Department> departments=new ArrayList<>();
	private List<SubDepartment> subDepartments=new ArrayList<>();
	private List<UserRole> userRoles=new ArrayList<>();
	private List<UsersEntity> users=new ArrayList<>();

}
