package com.finexcore.fcls.usc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.ConfigMessages;

@Repository
public interface MsgConfigRepo extends JpaRepository<ConfigMessages, String> {

}
