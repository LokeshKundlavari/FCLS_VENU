//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : IpInformationImpl							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Sylvanus		                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import com.ip2location.IP2Location;
import com.ip2location.IPResult;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class IpInformationImpl
{
	@Autowired
	private HttpServletRequest request;

	// get client ip from incoming http request
	public String getIpAddress()
	{
		String remoteAdr = "";
		if (request != null)
		{
			remoteAdr = request.getHeader("X-FORWADED-FOR");
			if (remoteAdr == null || "".equals(remoteAdr))
			{
				remoteAdr = request.getRemoteAddr();
			}
		}
		return remoteAdr;
	}

	public String getIpAddress(String ipaddress)
	{
		if (null == ipaddress || ipaddress.trim().isEmpty())
			return getIpAddress();
		return ipaddress;
	}

	public String getCountry()
	{
		String country = getIpLocation(getIpAddress(), IpDetailType.CTRY);
		log.info("********************************* " + country);
		initCountryCodeMapping();
		return country;
	}

	public String getCountry(String ipaddress)
	{
		if (null == ipaddress || ipaddress.trim().isEmpty())
			return getCountry();
		String country = getIpLocation(ipaddress, IpDetailType.CTRY);
		log.info("********************************* " + country);
		initCountryCodeMapping();
		return country;
	}

	// The substring was added to cater for the current location size in all
	// entities
	// This should be removed when the Db location size is increase
	// Sudharkar to advise.
	public String getLocation()
	{
		String location = getIpLocation(getIpAddress(), IpDetailType.LOC);
		return (null != location && location.length() > 3) ? location.substring(0,3) : location;
	}

	// The substring was added to cater for the current location size in all
	// entities
	// This should be removed when the Db location size is increase
	// Sudharkar to advise .
	public String getLocation(String ipAddress)
	{
		if (null == ipAddress || ipAddress.trim().isEmpty())
			return getLocation();
		String location = getIpLocation(ipAddress, IpDetailType.LOC);
		return (null != location && location.length() > 3) ? location.substring(0,3) : location;
	}

	private Map<String, Locale> localeMap;

	private void initCountryCodeMapping()
	{
		String[] countries = Locale.getISOCountries();
		localeMap = new HashMap<String, Locale>(countries.length);
		for (String country : countries)
		{
			Locale locale = new Locale("", country);
			localeMap.put(locale.getISO3Country().toUpperCase(), locale);
		}
	}

	private String getIpLocation(String ip, IpDetailType ipDetailType)
	{
		IP2Location loc = new IP2Location();

		IPResult rec = null;
		try
		{
			File file = ResourceUtils.getFile("classpath:iplocation/IP2LOCATION-LITE-DB3.BIN");
			InputStream in = new FileInputStream(file);
			loc.Open(in.readAllBytes());
			rec = loc.IPQuery(ip);
		} catch (IOException e)
		{
			log.info("Exception: " + e.getMessage());
			return "";
		}

		if ("OK".equals(rec.getStatus()))
		{
			return IpDetailType.CTRY.equals(ipDetailType) ? rec.getCountryShort() : rec.getCity();
		} else if ("EMPTY_IP_ADDRESS".equals(rec.getStatus()))
			log.info("IP address cannot be blank.");
		else if ("INVALID_IP_ADDRESS".equals(rec.getStatus()))
			log.info("Invalid IP address.");
		else if ("MISSING_FILE".equals(rec.getStatus()))
			log.info("Invalid database path.");
		else if ("IPV6_NOT_SUPPORTED".equals(rec.getStatus()))
			log.info("This BIN does not contain IPv6 data.");
		else
			log.info("Unknown error." + rec.getStatus());
		log.info("Java Component: " + rec.getVersion());
		log.info("getIpLocation-ip: " + ip);

		return "";
	}

	private enum IpDetailType
	{
		CTRY, LOC;
	}
}
