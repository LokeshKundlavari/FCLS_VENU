//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : MsgRespEnum.java                            //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : 08Feb2024                                   //
//     Code Review by                   : (Code reviewed name)                        //
//     Code Review on                   : (Review on date)                            //
//     Description                      : This class enables for a variable to be a   //
//										  set of predefined named values or constants.//
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.types;

import java.util.Arrays;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.SneakyThrows;

@Getter
@AllArgsConstructor
public enum InternalMsgRespEnum {

	SUCCESS("SUCCESS", "Successfully performed the transaction."),

	ERR("ERROR", "Internal System Error"),

	ERRORILLEG("ERROR", "Illegal Argument Exception"),

	ERRORNORES("ERROR", "No Resource Found Exception"),

	ERRORDUPRES("ERROR", "Resource Already Exists Exception"),

	ERRCONFLICT("ERROR", "Conflict Exception"),

	ERRCUSTOM("ERROR", "System Error"),

	FAIL("FAIL", "Invalid data."),

	FAILNOACCESS("FAIL", "Access Denied."),

	FAILVAL("FAIL", "Failed in validation."),

	NORECORD("INFO", "No record found.");

	private String code;

	private String desc;

	@SneakyThrows
	public static InternalMsgRespEnum getEnumByCode(final String code) {
		return getList().stream().filter(r -> r.getCode().equals(code)).findAny().orElse(null);
	}

	public static boolean isValidCode(final String code) {
		return getEnumByCode(code) != null;
	}

	public static String getDescByCode(final String code) {
		InternalMsgRespEnum e = getEnumByCode(code);
		return e != null ? e.getDesc() : "";
	}

	public static List<InternalMsgRespEnum> getList() {
		return Arrays.asList(InternalMsgRespEnum.values());
	}
	
	public void setDesc(String desc) {
        this.desc = desc;
    }
	
	public static void main(String[] args) {
        String msg = "New Description";
        InternalMsgRespEnum.ERRCUSTOM.setDesc(msg);
        System.out.println("msg: " + InternalMsgRespEnum.ERRCUSTOM.getDesc());

    }

}
