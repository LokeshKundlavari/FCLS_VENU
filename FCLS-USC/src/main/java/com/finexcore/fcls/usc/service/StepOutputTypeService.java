package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.model.Response;

public interface StepOutputTypeService {

	Response createStepOutputType(Object req);

	Response getStepOutputTypes(Object stepOutputCategoryRid);

	Response validateStepOutputType(Object req);

}