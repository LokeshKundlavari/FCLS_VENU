//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RuleStatusEnum                              //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : 11Oct2023                                   //
//     Code Review by                   : NA                                          //
//     Code Review on                   : NA                                          //
//     Description                      : For Status code and description             //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.types;

import java.util.Arrays;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleStatusEnum {

	ACT("Active"),

	INC("Inactive"),

	REV("Review"),

	REJ("Rejected"),

	DIS("Disabled"),

	DEL("Deleted");

	private String desc;

	public static RuleStatusEnum getByCode(String code) {
		return isValidCode(code) ? RuleStatusEnum.valueOf(code) : null;
	}

	public static boolean isValidCode(String code) {
		try {return RuleStatusEnum.valueOf(code) != null;} catch (Exception e) {return false;}
	}

	public static List<RuleStatusEnum> getList() {
		return Arrays.asList(RuleStatusEnum.values());
	}

}
