package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finexcore.fcls.usc.data.model.PreAdviceQueueViewDTO;

public interface PreAdviceQueueRepository extends JpaRepository<PreAdviceQueueViewDTO, String> {

	List<PreAdviceQueueViewDTO> findByEventStatus(String eventStatus);

	List<PreAdviceQueueViewDTO> findByEventStatusInAndWorkflowStatusIn(List<String> eventStatuses,
			List<String> workflowStatuses);
	
	long countByEventStatus(String eventStatus);

	long countByEventStatusInAndWorkflowStatusIn(List<String> eventStatuses, List<String> workflowStatuses);

}
