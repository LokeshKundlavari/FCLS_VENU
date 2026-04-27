package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.finexcore.fcls.usc.data.entity.Branch;
import com.finexcore.fcls.usc.data.entity.Department;
import com.finexcore.fcls.usc.data.entity.SubDepartment;
import com.finexcore.fcls.usc.data.entity.Team;
import com.finexcore.fcls.usc.data.entity.TimeRegion;
import com.finexcore.fcls.usc.data.entity.UserRole;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

import lombok.Data;

@Data
public class UserRoleInquireDTO {

	private UserRole userRole;
	private List<TimeRegion> timeRegions = new ArrayList<>();	// no main
	private List<UserResponseDTO<Branch>> branches = new ArrayList<>();			// isMainUserRole
	private List<UserResponseDTO<Department>> departments = new ArrayList<>();	// isMainUserRole
	private List<UserResponseDTO<SubDepartment>> subDepartments = new ArrayList<>();	// isMainUserRole
	private List<Team> teams = new ArrayList<>();				// no main
	private List<UsersEntity> users = new ArrayList<>();		// no main
	private Map<String, List<String>> userFunctions;
	private List<Object> userFunctionRid;

}
