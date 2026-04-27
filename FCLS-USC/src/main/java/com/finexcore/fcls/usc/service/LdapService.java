//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : LdapRepo.java                         	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 17Nov2023                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : LDAP Repository from AD Server              //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Service;


@Service
public class LdapService {
	
	@Value("${ldap.filter.objectClass}")
	private String objectClass;
	
	@Value("${ldap.filter.user}")
	private String filter;

	@Value("${ldap.filter.group}")
	private String group;

	@Autowired
	private LdapTemplate ldapTemplate;
	
	public boolean authenticateLdapUser(String userId, String pass) {
		boolean validLdapUser = false;
		try {
			String query = "(&(objectClass=" + objectClass + ")(" + filter + "=" + userId + ")" + group + ")";
			validLdapUser = ldapTemplate.authenticate("", query, pass);
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println("Authenticate LDAP User ["+userId+"] result: " + validLdapUser);
		return validLdapUser;
	}

}
