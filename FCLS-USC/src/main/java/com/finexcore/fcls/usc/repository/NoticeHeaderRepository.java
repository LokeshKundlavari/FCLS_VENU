package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.NoticeHeader;

public interface NoticeHeaderRepository extends GenericRepository<NoticeHeader> {

	NoticeHeader findByEventHeaderRid(String eventHeaderRid);

	NoticeHeader findByEventHeaderRidAndNoticeTemplateRid(String eventHeaderRid, String noticeTemplateRid);

}
