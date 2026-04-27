package com.finexcore.fcls.usc.data.model;

import lombok.Data;

@Data
public class LoanSubModuleDashBoardDTO {

	private int totalLoansCount=0;
	private int activeLoansCount=0;
	private int inactiveLoansCount=0;
	private int overDueLoansCount=0;
	private int performingLoansCount=0;
	private int dueTodayLoansCount=0;

	private EventStatusDTO allEvents;

	private EventStatusDTO preAdviceEvents;

	private EventStatusDTO pastDueEvents;

	private EventStatusDTO loanChangeEvents;

	private NoticeStatusDTO allNotices;

	private NoticeStatusDTO preAdviceNotices;

	private NoticeStatusDTO intentNotices;

	private NoticeStatusDTO rateSettingNotices;

}
