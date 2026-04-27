//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FclsUtilitiesServiceImpl.java               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 09March2024         						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.finexcore.fcls.usc.data.model.CountryDetails;
import com.finexcore.fcls.usc.data.model.LocationDetails;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.StatusRespError;
import com.finexcore.fcls.usc.data.model.UtilCountry;
import com.finexcore.fcls.usc.data.model.UtilLocation;
import com.finexcore.fcls.usc.data.types.InternalMsgRespEnum;
import com.finexcore.fcls.usc.service.FclsUtilitiesService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FclsUtilitiesServiceImpl implements FclsUtilitiesService {

	private final JdbcTemplate jdbcTemplate;
	private final MsgConfigService msgService;
	
	//XXX: to improvise the approach and avoid using native query

	@Override
	public Response getCountryDetails(Object object) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<CountryDetails> countries = new ArrayList<>();
		try {
			String jsonStr = mapper.writeValueAsString(getCountryDetails());
			countries = mapper.readValue(jsonStr, new TypeReference<List<CountryDetails>>() {});
		} catch (Exception e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		return CommonUtils.successResponseList(msg, countries);
	}
	
	public List<Map<String, Object>> getCountryDetails() {
		String sqlQuery = "SELECT " +
                "tc.CTY_CDE_COUNTRY AS countryCode, " +
                "tc.CTY_DSC_COUNTRY AS countryDesc, " +
                "al.LNG_CDE_LANGUAGE AS languageCode, " +
                "al.LNG_DSC_LANGUAGE AS languageDesc, " +
                "ac.CCY_CDE_CURRENCY AS currencyCode, " +
                "ac.CCY_DSC_CURRENCY AS currencyDesc " +
                "FROM TLS_COUNTRY tc " +
                "LEFT JOIN ( " +
                "SELECT " +
                "CCY_CDE_COUNTRY, " +
                "CCY_CDE_CURRENCY, " +
                "CCY_DSC_CURRENCY, " +
                "ROW_NUMBER() OVER (PARTITION BY CCY_CDE_COUNTRY ORDER BY CCY_CDE_CURRENCY) AS rn " +
                "FROM TLS_CURRENCY " +
                "WHERE CCY_IND_ACTIVE = 'Y' " +
                ") ac ON ac.CCY_CDE_COUNTRY = tc.CTY_CDE_COUNTRY AND ac.rn = 1 " +
                "LEFT JOIN ( " +
                "SELECT " +
                "LNG_CDE_COUNTRY, " +
                "LNG_CDE_LANGUAGE, " +
                "LNG_DSC_LANGUAGE, " +
                "ROW_NUMBER() OVER (PARTITION BY LNG_CDE_COUNTRY ORDER BY LNG_CDE_LANGUAGE) AS rn " +
                "FROM TLS_LANGUAGE " +
                "WHERE LNG_IND_ACTIVE = 'Y' " +
                ") al ON al.LNG_CDE_COUNTRY = tc.CTY_CDE_COUNTRY AND al.rn = 1 " +
                "ORDER BY tc.CTY_CDE_COUNTRY";
		log.info("sqlQuery: {}", sqlQuery);
		return jdbcTemplate.queryForList(sqlQuery);
	}
	
	@Override
	public Response getCountries(Object object) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<UtilCountry> countries = new ArrayList<>();
		try {
			InputStream inputStream = getClass().getResourceAsStream("/fcls_countries.json");
			countries = mapper.readValue(inputStream,
					new com.fasterxml.jackson.core.type.TypeReference<List<UtilCountry>>() {
					});
			inputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		return CommonUtils.successResponseList(msg, countries);
	}

	@Override
	public Response getLocationDetails(Object object) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<LocationDetails> location = new ArrayList<>();
		try {
			String jsonStr = mapper.writeValueAsString(getLocationetails());
			location = mapper.readValue(jsonStr, new TypeReference<List<LocationDetails>>() {});
		} catch (IOException e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		return CommonUtils.successResponseList(msg, location);
	}
	
	public List<Map<String, Object>> getLocationetails() {
		String sqlQuery = "SELECT LOC_CDE_COUNTRY AS countryCode, LOC_CDE_LOCATION AS locationCode, LOC_DSC_LOCATION AS locationDesc FROM TLS_LOCATION tl ORDER BY LOC_CDE_LOCATION";
		log.info("sqlQuery: {}", sqlQuery);
		return jdbcTemplate.queryForList(sqlQuery);
	}
	
	@Override
	public Response getLocation(Object object) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Data");
		List<UtilLocation> location = new ArrayList<>();
		try {
			InputStream inputStream = getClass().getResourceAsStream("/fcls_location.json");
			location = mapper.readValue(inputStream,
					new com.fasterxml.jackson.core.type.TypeReference<List<UtilLocation>>() {
					});
			inputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
			return CommonUtils.failResponse(InternalMsgRespEnum.ERR,
					StatusRespError.builder().msgType(Constants.ERROR).msgCodeId("MSG002124").msgDisplay(msg).build());
		}
		return CommonUtils.successResponseList(msg, location);
	}

	@Override
	public Response ldapConnection(Object object) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
		String msg = "";
		List<String> userIds = new ArrayList<>();
		try {
			Map<String, Object> map = CommonUtils.getMap(object);
			String ldapUrl = (String) map.get("ldapUrl");
			String securityAuth = (String) map.get("securityAuth");
			String username = (String) map.get("username");
			String pass = (String) map.get("pass");
			String baseDN = (String) map.get("baseDN");
			String objectClass = (String) map.get("objectClass");
			String ssl = (String) map.get("ssl");
			//String filterCategory = (String) map.get("filterCategory"); //uid, cn, sn, ou, sAMAccountName
			String searchValue = (String) map.get("searchValue");

			Hashtable<String, String> env = new Hashtable<>();
			env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
			env.put(Context.PROVIDER_URL, ldapUrl);
			env.put(Context.SECURITY_AUTHENTICATION, securityAuth);
			env.put(Context.SECURITY_PRINCIPAL, username);
			env.put(Context.SECURITY_CREDENTIALS, pass);
			if (Constants.YES.equals(ssl))
				env.put("java.naming.ldap.factory.socket", "javax.net.ssl.SSLSocketFactory");

			try {
				InitialDirContext context = new InitialDirContext(env);
				msg = "LDAP connection successful!";

				SearchControls controls = new SearchControls();
				controls.setSearchScope(SearchControls.SUBTREE_SCOPE);
				controls.setReturningAttributes(new String[] {  "uid", "cn", "sn", "ou", "sAMAccountName" });

				String filter = "(objectClass=" + objectClass + ")";
				NamingEnumeration<SearchResult> results = context.search(baseDN, filter, controls);
				boolean isSearchValueExist = (searchValue != null && !searchValue.isEmpty());
				
				while (results.hasMore()) {
					SearchResult result = results.next();
					Attributes attrs = result.getAttributes();					
					
					if (attrs != null) {
						String uid = (attrs.get("uid") != null) ? (String) attrs.get("uid").get() : "";			        
				        String cn = (attrs.get("cn") != null) ? (String) attrs.get("cn").get() : "";
				        String ou = (attrs.get("ou") != null) ? (String) attrs.get("ou").get() : "";
				        String sAMAccountName = (attrs.get("sAMAccountName") != null) ? (String) attrs.get("sAMAccountName").get() : "";
				        
				        List<String> fields = Arrays.asList(uid, cn, ou, sAMAccountName);
				        
						boolean exist = true;
						if (isSearchValueExist) {
							exist = fields.contains(searchValue);
							if (exist) {
								userIds.add("[uid: " + uid + "], [cn: " + cn + "], [ou: " + ou + "], [sAMAccountName: "+sAMAccountName+"]");
								break;
							}							
						} else {
							userIds.add("uid: " + uid + " || cn: " + cn + " || ou: " + ou);
						}
					}					
				}
				context.close();
			} catch (NamingException e) {
				// LDAP connection failed
				msg = "LDAP connection failed: " + e.getMessage();
			}

		} catch (Exception e) {
			msg = "Exception error occur: " + e.getMessage();
			log.error(msg);
		}
		System.out.println(msg);
		return CommonUtils.successResponseList(msg, userIds);
	}

}