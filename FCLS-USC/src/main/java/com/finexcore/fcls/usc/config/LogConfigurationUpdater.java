//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LogConfigurationUpdater                     //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : LogConfigurationUpdater            		  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.config;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import com.finexcore.fcls.usc.data.entity.Logging;
import com.finexcore.fcls.usc.repository.LoggingRepository;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class LogConfigurationUpdater {
   
   private final LoggingRepository loggingRepository;
	
   @PostConstruct
	public void updateLogLevel() {
		Logging loggingEntity = loggingRepository.findByModuleRid("001MODSG336DW500000011750");
		LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
		Logger logger = context.getLogger("com.finexcore");
		logger.setLevel(Level.valueOf(loggingEntity.getLogLevelCode()));
		System.out.println("Log Level Updated: " + loggingEntity.getLogLevelCode());
	}
}
