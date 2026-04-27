package com.finexcore.fcls.usc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.finexcore.fcls.usc.data.entity.NoticeDeliveryHistory;

public interface NoticeDeliveryHistoryRepository extends GenericRepository<NoticeDeliveryHistory> {

	List<NoticeDeliveryHistory> findByNoticeDetailRid(String noticeDetailRid);
	
	List<NoticeDeliveryHistory> findByEventHeaderRid(String eventHeaderRid);
	
	@Query(value = "SELECT * FROM NoticeDeliveryHistoryView WHERE EVH_RID_EVENT IN (:eventRids)", nativeQuery = true)
	List<Object[]> findCustomNoticeDeliveryHistory(@Param("eventRids") List<String> eventRids);

	
	
}
