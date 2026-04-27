package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.NoticeDetail;

public interface NoticeDetailRepository extends GenericRepository<NoticeDetail> {
	
	List<NoticeDetail> findByNoticeHeaderRid(String noticeHeaderRid);
	
	NoticeDetail findByNoticeHeaderRidAndIsFinalVersion(String noticeHeaderRid,String isFinalVersion);

}
