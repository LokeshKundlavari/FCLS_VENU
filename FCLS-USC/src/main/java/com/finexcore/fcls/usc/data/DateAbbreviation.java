//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : DateAbbreviation                   		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                          	  //
//		Written on                      : 18Dec2023                                   //
//      Code Review by                  : Charm Bautista                 		      //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Date Abbrevation for Rule Engine			  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.data;

public enum DateAbbreviation
{
	D("Day"), M("Month"), Y("Year"), W("Week"), T("Today"), S("Spot: two business days' time"),
	N("The next business day"), X("Day, rel;ative to the next business day");

	private final String description;

	DateAbbreviation(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}