//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Constants                                   //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : July2023                                    //
//     Code Review by                   : Waliu Faleye                                //
//     Code Review on                   : 21Aug2023                                   //
//     Description                      : Putting all the constant words used in      //
//										  the code.									  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.utils;

public class Constants {

	private Constants() {
	}

	public static final String SUCCESSFUL = "SUCCESSFUL";
	public static final String SUCCESS = "SUCCESS";
	public static final String FAILED = "FAILED";
	public static final String PASS = "PASS";
	public static final String FAIL = "FAIL";
	public static final String ERROR = "ERROR";
	public static final String WARNING = "WARNING";
	public static final String INFO = "INFO";
	public static final String ACTIVE = "ACTIVE";
	public static final String INACTIVE = "INACTIVE";
	public static final String COMPLETED = "COMPLETED";
	public static final String PENDING = "PENDING";
	public static final String YES = "Y";
	public static final String NO = "N";
	public static final String EMPTY_OBJECT = "{}";
	public static final String INVALID = "INVALID";
	
	public static final String DATE_FORMAT_TIME = "yyyy-MM-dd hh:mm:ss a";
	
	//Event Code
	public static final String EVENT_CREATE = "CRE";
	public static final String EVENT_CHANGE = "CHG";	
	
	public static final String LOGGING_DEFAULT_USER = "LOGIN_USER";
	public static final String LOGGING_DEFAULT_IP = "192.168.1.1";
	public static final String LOGGING_DEFAULT_CNTRY = "AE";
	public static final String LOGGING_DEFAULT_LOC = "DU";

	// Message Configuration Related
	public static final String MSGCONFIG_NAME = "msgConfig";
	public static final String MSGCONFIG_BEAN = "msgConfigBean";
	public static final String MSGCONFIG_CODE_ID = "msgCodeId";
	public static final String MSGCONFIG_DEFAULT_PARAM = "{{0}}";
	public static final String MSGCONFIG_PARAM_PREFIX = "{{";
	public static final String MSGCONFIG_PARAM_SUFFIX = "}}";

	// RID Business Object
	public static final String RID_CONFIG = "001";
	public static final String RID_PARTY = "002";
	public static final String RID_DEAL = "003";
	public static final String RID_FAC = "004";
	public static final String RID_LOAN = "005";
	public static final String RID_DISC_LOAN = "006";
	public static final String RID_EXPOSURES = "007";

	// Validate Methods
	public static final String HTTP_POST = "POST";
	public static final String HTTP_PATCH = "PATCH";
	public static final String HTTP_ALL = "ALL";
	public static final String METHOD_WF_STAGE = "WFSTAGE";
	public static final String METHOD_WF_ACTION = "WFACTION";

	public static final String SUCCESS_STATUS = "success";
	public static final String FAILURE_STATUS = "failed";

	// Security Profiles
	public static final String SEC_PROFILE_NO_AUTH = "noauth";
	public static final String SEC_PROFILE_BASIC_AUTH = "basicauth";
	public static final String SEC_PROFILE_JWT_AUTH = "jwtauth";
	public static final String SEC_PROFILE_LDAP_AUTH = "ldapauth";
	
	// Common status (currently using: Event Header, Workflow)
	public static final String STATUS_PEND = "PEND";
	public static final String STATUS_ACTIVE = "ACTIV";
	public static final String STATUS_INACTIVE = "INACT";
	public static final String STATUS_COMP = "COMP";
	public static final String STATUS_CURR = "CURR";
	public static final String STATUS_APRVD = "APRVD";
	public static final String STATUS_REJCD = "REJCD";
	
	// User Function
	public static final String MODULE = "MODULE";
	public static final String SUBMODULE = "SUBMODULE";
	public static final String EVENT = "EVENT";
	public static final String EVENTSTEP = "EVENTSTEP";
	public static final String SCREEN = "SCREEN";
	public static final String TAB = "TAB";
	public static final String FRAME = "FRAME";
	public static final String BUTTON = "BUTTON";
	
	public static final String DATA_ENTITY = "content";
	
}
