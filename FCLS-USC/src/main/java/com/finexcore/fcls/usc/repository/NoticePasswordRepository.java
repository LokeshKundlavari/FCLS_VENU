package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.NoticePassword;

public interface NoticePasswordRepository extends GenericRepository<NoticePassword> {

	NoticePassword findByIsActive(String isActive);

}
