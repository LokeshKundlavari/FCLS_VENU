package com.finexcore.fcls.usc.data.model;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
public class NoticeComparisionDTO {

	private String noticeTempalteRid;

	private String currentNoticeRid;
	
	private String baseNoticeRid;

	private String currentNoticeTrackChangesJSX;
	
	private String currentNoticeFinalPreviewJSX;
	
	private List<TemplateChangesTrackDTO> changes;

}
