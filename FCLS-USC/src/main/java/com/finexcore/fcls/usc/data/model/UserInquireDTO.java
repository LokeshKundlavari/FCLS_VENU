package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.ProcessingUnit;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

import lombok.Data;

@Data
public class UserInquireDTO {

	private UsersEntity user;
	private List<UserResponseDTO<TimeRegion>> timeRegions = new ArrayList<>(); // main
	private List<UserResponseDTO<Branch>> branches = new ArrayList<>(); // main
	private List<UserResponseDTO<ProcessingUnit>> processingUnits = new ArrayList<>(); // main
	private List<UserResponseDTO<Department>> departments = new ArrayList<>(); // main
	private List<UserResponseDTO<SubDepartment>> subDepartments = new ArrayList<>(); // main
	private List<UserResponseDTO<UserRole>> userRoles = new ArrayList<>(); // main
	private List<Team> teams = new ArrayList<>(); // no main

	public UserInquireDTO() {
		// default constructor
	}

}
