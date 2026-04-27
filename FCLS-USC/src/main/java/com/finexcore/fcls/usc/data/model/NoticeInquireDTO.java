package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class NoticeInquireDTO {

	private String noticeTempalteRid;
	
	private String noticeHeaderRid;

	private String currentNoticeRid;

	private String currentNoticeFinalPreviewJSX;

	private String currentNoticeTrackChangesJSX;

	private String workflowStepRid;

	private List<TemplateChangesTrackDTO> changes;

	private List<Map<String, Object>> allVersions = new ArrayList<>();

	private String isWaivedOutput;
	
	private String toEmails;
	
	private String ccEmails;
	
	private String bccEmails;
	
	private String faxDetails;
	
	private Map<String,Object> actualData;
	
	private String fileName;

}
