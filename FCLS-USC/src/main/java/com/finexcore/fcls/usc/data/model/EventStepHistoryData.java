//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : CountryDetails.java                         //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 24April2024                                 //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import java.sql.Clob;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.finexcore.fcls.usc.utils.CommonUtils;

import lombok.Data;
import lombok.SneakyThrows;

public record EventStepHistoryData(String ridEventStep, String stepAction, Object stepComments, String userRid,
		String userCode, String userFirstName, String userLastName, String userRoleName, Integer userRoleGrade,
		LocalDateTime createTimeStamp) {

	@SneakyThrows
	public String readComments() {
		Clob clob = (Clob) stepComments;
		if(clob == null){
			return null;
		}
		return CommonUtils.clobToString(clob);
	}
}
