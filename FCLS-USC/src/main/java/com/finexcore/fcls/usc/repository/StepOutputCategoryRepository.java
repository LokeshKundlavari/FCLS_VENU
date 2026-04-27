package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.StepOutputCategory;

public interface StepOutputCategoryRepository extends GenericRepository<StepOutputCategory> {

	StepOutputCategory findByOutputCategoryCode(String outputCategoryCode);

}