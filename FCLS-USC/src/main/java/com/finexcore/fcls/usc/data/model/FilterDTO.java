package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.UserTableFilter;

import lombok.Data;

@Data
public class FilterDTO {

	private List<UserTableFilter> createdFilters = new ArrayList<>();
	private UserTableFilter defaultFilters;
	private List<UserTableFilter> favouriteFilters = new ArrayList<>();
	private List<UserTableFilter> sharedFilters = new ArrayList<>();

}
