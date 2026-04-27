package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.StepOutputType;

public interface StepOutputTypeRepository extends GenericRepository<StepOutputType> {

	List<StepOutputType> findByStepOutputCategoryRid(String stepOutputCategoryRid);

	StepOutputType findByStepOutputCategoryRidAndOutputTypeCode(String stepOutputCategoryRid, String outputTypeCode);

}
