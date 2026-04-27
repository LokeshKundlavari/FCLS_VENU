//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : MsgConfigBean                               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : August2023                                  //
//		Code Review by                  : Waliu Faleye                                //
//		Code Review on                  : 17August2023                                //
//		Description                     : This bean will hold all the messages from db //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;

import com.finexcore.fcls.usc.data.entity.ConfigMessages;
import com.finexcore.fcls.usc.repository.MsgConfigRepo;
import com.finexcore.fcls.usc.utils.Constants;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Configuration(Constants.MSGCONFIG_NAME)
public class MessageConfig {

	private final MsgConfigRepo repo;

	@Transactional
	@Bean(name = Constants.MSGCONFIG_BEAN)
	public List<ConfigMessages> getAllMsgConfig() {
		log.info("Calling the Message Config Bean...");
		return repo.findAll(Sort.by(Sort.Direction.ASC, Constants.MSGCONFIG_CODE_ID));
	}
	
}
