//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : UserTableFilterService					  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.service;

import com.finexcore.fcls.usc.data.entity.UserTableFilter;
import com.finexcore.fcls.usc.data.model.Response;

public interface UserTableFilterService extends CommonService<Response, UserTableFilter> {

	Response actOrFavFilter(Object object);

	Response markAsDefaultFilter(Object object);
	
	Response getFiltersOfUser(Object object);
	
	Response createFilterBasedOnDTO(Object object);
	
	Response updateFilterBasedOnDTO(Object object);
}
