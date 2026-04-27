package com.finexcore.fcls.usc.data.model;

import lombok.Data;

@Data
public class NoticeCreateDTO {

	private String noticeTemplateRid;

	private String baseNoticeHtml;

	private String changedNoticeHtml;

	private String isCarryForward;
	
	private String changedNoticeRid;
	
	private String isWaivedOutput;

	private String toEmails;

	private String ccEmails;

	private String bccEmails;
	
	private String faxDetails;
	
	private String maturingFacilityLoanRids;

}
