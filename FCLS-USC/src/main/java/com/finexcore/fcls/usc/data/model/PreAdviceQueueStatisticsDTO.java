package com.finexcore.fcls.usc.data.model;

import java.util.Map;

import lombok.Data;

@Data
public class PreAdviceQueueStatisticsDTO {

	private Map<String, Long> workflowStatus;

	private Map<String, Long> eventStatus;

	private Map<String, Long> queueStatus;

	private Long inputQueueCount;
	private Long approvalQueueCount;
	private Long completeQueueCount;
	private Long abortQueueCount;
}
