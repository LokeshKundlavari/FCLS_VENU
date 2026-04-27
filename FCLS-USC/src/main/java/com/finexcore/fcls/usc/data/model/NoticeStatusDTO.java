package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class NoticeStatusDTO {
	
	private int totalNoticesCount=0;
	private List<Map<String, Object>> totalNotices=new ArrayList<>();

	private int sentNoticesCount=0;
	private List<Map<String, Object>> sentNotices=new ArrayList<>();

	private int forwardNoticesCount=0;
	private List<Map<String, Object>> forwardNotices=new ArrayList<>();

	private int resendNoticesCount=0;
	private List<Map<String, Object>> resendNotices=new ArrayList<>();

	private int failedNoticesCount=0;
	private List<Map<String, Object>> failedNotices=new ArrayList<>();


}
