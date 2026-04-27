//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : AbsoluteRelative                   		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Rule Engine Enum for date type			  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.data;

public enum AbsoluteRelative
{
	A("Absolute"), R("Relative");

	private final String description;

	AbsoluteRelative(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
