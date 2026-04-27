package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface StepOutputCategoryService {
	
	Response createStepOutputCategory(Object req);

	Response validateStepOutputCategory(Object req);
	
	Response getAllStepOutputCategories(Object req);

}