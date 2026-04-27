package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.FilterCondition;
import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.entity.UserTablePreference;
import com.finexcore.fcls.usc.data.entity.UsersEntity;

import lombok.Data;

@Data
public class FilterInquireDTO {

	private UserTableFilter filter;
	private List<FilterCondition> filterConditions = new ArrayList<>();
	private List<UsersEntity> sharedUsers = new ArrayList<>();
	private List<UserTablePreference> userTablePreferences = new ArrayList<>();

}
