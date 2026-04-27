//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: XXXXXXX															// 
//	Company					: FINEXCORE Software Solutions											// 
//	Written by				: Lakshit Sharma														// 
//	Written on				: 07-Dec-2023															// 
//	Code Review by			: Code reviewed name													// 
//	Code Review on			: Review on date in DD-MMM-YYYY											// 
//	Description				: Description of the program/class/routine								// 
//																									// 
//**************************************************************************************************// 
package com.finexcore.fcls.usc.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.utils.HttpUtils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/IP")
@RestController
public class AuditController {

//
//	    @GetMapping("/user/ip")
//	    public String getUserIP() {
//	    	 String ipAddress = request.getHeader("X-Forwarded-For");
//	         if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
//	             ipAddress = request.getRemoteAddr();
//	         }
//	         return ipAddress;
//	    }

	@RequestMapping(method = RequestMethod.GET, value = "/client-ip-address", produces = MediaType.TEXT_PLAIN_VALUE)
	@ResponseBody
	public String getClientIPAddress(HttpServletRequest request) {
		String ip = HttpUtils.getRequestIP(request);
		return "Client IP Address: " + ip;
	}
}
