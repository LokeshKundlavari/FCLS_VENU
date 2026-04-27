package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.EventOutput;

public interface EventOutputRepository extends GenericRepository<EventOutput> {

	EventOutput findByOutputCategoryRid(String outputCategoryRid);

	List<EventOutput> findByEventHeaderRidAndOutputCategoryRid(String eventHeaderRid, String outputCategoryRid);

	List<EventOutput> findByEventHeaderRidAndOutputCategoryRidAndIsCarryForward(String eventHeaderRid,
			String outputCategoryRid, String isCarryForward);
	
	EventOutput findByOutputRid(String outputRid);
	
	List<EventOutput> findByEventHeaderRid(String eventHeaderRid);
	
	List<EventOutput> findByEventHeaderRidAndOutputCategoryRidAndIsCarryForwardAndIsWaivedOutput(String eventHeaderRid,
			String outputCategoryRid, String isCarryForward,String isWaivedOutput);
	
	List<EventOutput> findByEventHeaderRidAndOutputCategoryRidAndIsWaivedOutput(String eventHeaderRid,
			String outputCategoryRid,String isWaivedOutput);
	
}
