package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class EventStatusDTO {
	
	private int totalEventsCount=0;
	private List<Map<String,Object>> totalEvents=new ArrayList<>();
	
	private int completedEventsCount=0;
	private List<Map<String,Object>> completedEvents=new ArrayList<>();

	private int pendingEventsCount=0;
	private List<Map<String,Object>> pendingEvents=new ArrayList<>();

	private int inputEventsCount=0;
	private List<Map<String,Object>> inputEvents=new ArrayList<>();

	private int reviewEventsCount=0;
	private List<Map<String,Object>> reviewEvents=new ArrayList<>();

	private int approveEventsCount=0;
	private List<Map<String,Object>> approveEvents=new ArrayList<>();

}
