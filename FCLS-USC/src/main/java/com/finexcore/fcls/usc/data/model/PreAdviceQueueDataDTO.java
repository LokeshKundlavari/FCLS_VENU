package com.finexcore.fcls.usc.data.model;

import java.util.List;

import lombok.Data;

@Data
public class PreAdviceQueueDataDTO {

	private int pendingQueueInputDataCount;
	private List<PreAdviceQueueViewDTO> pendingQueueInputData;

	private int pendingQueueApprovalDataCount;
	private List<PreAdviceQueueViewDTO> pendingQueueApprovalData;

	private int eventStatusCompleteDataCount;
	private List<PreAdviceQueueViewDTO> eventStatusCompleteData;

	private int eventStatusAbortDataCount;
	private List<PreAdviceQueueViewDTO> eventStatusAbortData;
}
