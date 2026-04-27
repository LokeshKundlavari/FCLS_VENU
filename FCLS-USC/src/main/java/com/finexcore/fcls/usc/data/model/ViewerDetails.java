//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : WorkflowStageUser.java                      //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 27May2024                                   //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to create/read data  // 
//										  in JSON format to perform transaction		  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class ViewerDetails {

	private String objectRid;
	private String userRid;
	private String userFullName;
	private String ownerFlag;
//	private String ownerUserRid;
//	private String ownerUserId;
//	private String ownerFullName;
//	private String msgDisplay;
	private boolean lock;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		ViewerDetails that = (ViewerDetails) o;
		return Objects.equals(objectRid, that.objectRid);
	}

	@Override
	public int hashCode() {
		return Objects.hash(objectRid);
	}

}