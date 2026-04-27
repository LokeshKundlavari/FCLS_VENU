package com.finexcore.fcls.usc.data.model;

import java.util.List;

import lombok.Data;

@Data
public class LoanDashboardDTO {

	private int completedEventsCount;
	private List<Object> completedEvents;

	private int pendingEventsCount;
	private List<Object> pendingEvents;

	private int inputEventsCount;
	private List<Object> inputEvents;

	private int reviewEventsCount;
	private List<Object> reviewEvents;

	private int approveEventsCount;
	private List<Object> approveEvents;

	private int totalNoticesCount;
	private List<Object> totalNotices;

	private int sentNoticesCount;
	private List<Object> sentNotices;

	private int forwardNoticesCount;
	private List<Object> forwardNotices;

	private int resendNoticesCount;
	private List<Object> resendNotices;

	private int failedNoticesCount;
	private List<Object> failedNotices;

}
