package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.GlobalParameterValue;

public interface GlobalParameterValueRepository extends GenericRepository<GlobalParameterValue> {

	List<GlobalParameterValue> findByGlobalParameterRid(String globalParameterRid);

	GlobalParameterValue findByGlobalParameterRidAndBranchRid(String globalParameterRid, String branchRid);
	
	GlobalParameterValue findByGlobalParameterRidAndApplyAllBranches(String globalParameterRid, String applyAllBranches);

}
