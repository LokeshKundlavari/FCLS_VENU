//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : AttributeType		                   		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Field code type for Rule Engine			  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.data;

public enum AttributeType {
	Code, Text, RID, Number, Date, DateTime, Amount,

	// Not Used

	Currency, CountryCode, Boolean, Integer, Decimal, String, Nullable, Object,Timestamp
}
