//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EmailConfig                   			  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Free marker templates path configuration	  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.ui.freemarker.FreeMarkerConfigurationFactoryBean;

@Configuration
public class EmailConfig {
	
	@Primary  
    @Bean   
    public FreeMarkerConfigurationFactoryBean factoryBean() {  
         FreeMarkerConfigurationFactoryBean bean=new FreeMarkerConfigurationFactoryBean();  
         bean.setTemplateLoaderPath("classpath:/templates");  
         return bean;  
    }  

}
