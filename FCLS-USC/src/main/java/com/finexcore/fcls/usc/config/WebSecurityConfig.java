//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WebSecurityConfig.java                      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 17Nov2023                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : LDAP Configuration in Security              //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.finexcore.fcls.usc.utils.Constants;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Configuration
public class WebSecurityConfig {

	private final PropertiesConfig prop;

	@Bean
	@SuppressWarnings({ "deprecation", "removal" })
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		switch (prop.getSecurityProfile()) {
		case Constants.SEC_PROFILE_NO_AUTH: {
			//This section is temporary as the rest of the configuration is not ready
			http.authorizeRequests().anyRequest().permitAll();
			break;
		}
		case Constants.SEC_PROFILE_BASIC_AUTH: {
			//This section is temporary as the rest of the configuration is not ready
			http.authorizeRequests().anyRequest().permitAll();
			break;
		}
		case Constants.SEC_PROFILE_JWT_AUTH: {
			//This section is temporary as the rest of the configuration is not ready
			http.authorizeRequests().anyRequest().permitAll();
			break;
		}
		case Constants.SEC_PROFILE_LDAP_AUTH: {
			if (Constants.YES.equals(prop.getLdap().get("enable"))) {
				// http.authorizeRequests().anyRequest().fullyAuthenticated().and().formLogin();
				http.csrf().disable().authorizeRequests().anyRequest().permitAll();
			} else
				http.authorizeRequests().anyRequest().fullyAuthenticated();
			break;
		}
		default:
			http.authorizeRequests().anyRequest().permitAll();
		}
		return http.build();
	}

	@Autowired
	public void configure(AuthenticationManagerBuilder auth) throws Exception {
		if (Constants.YES.equals(prop.getLdap().get("enable")))
			auth.ldapAuthentication().userDnPatterns(prop.getLdap().get("dn"))
					.groupSearchBase(prop.getLdap().get("search")).contextSource().url(prop.getLdap().get("url")).and()
					.passwordCompare().passwordEncoder(new BCryptPasswordEncoder()).passwordAttribute("userPassword");
	}

}