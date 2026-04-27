package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.NoticeTemplate;

public interface NoticeTemplateRepository extends GenericRepository<NoticeTemplate> {

	NoticeTemplate findByEventRidAndTemplateCode(String eventRid, String templateCode);

}
