package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.WorkflowSteps;
import com.finexcore.fcls.usc.data.entity.Workflows;

import lombok.Data;

@Data
public class WorkflowInquireDTO {

	private Workflows workflow;
	private List<WorkflowSteps> workflowSteps = new ArrayList<>();
}
