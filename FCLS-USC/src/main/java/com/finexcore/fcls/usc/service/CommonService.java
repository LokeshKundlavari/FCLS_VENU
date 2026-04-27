//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : CommonService.java                 		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 16Dec2023            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : This generic approach enable adaptable and  //
//										  reusable code by parameterizing types. The  //
//										  purpose is to enhance flexibility, enforce  //
//										  type safety, promote abstraction, support   //
//										  type-safe collections, and improve code     // 
//										  clarity. It is also for handling diverse    // 
//										  data types, ensuring compile-time safety,   // 
//										  eliminating casting, and enhancing overall  // 
//										  code readability.							  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import java.util.List;

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.data.model.Response;

public interface CommonService<T extends Response, E extends GenericEntity<E>> {

	public abstract T getData(Object req);

	public abstract T create(Object req);

	public abstract T update(Object req);

	public abstract T delete(Object req);

	public abstract T validate(Object req, String httpMethod);

	public abstract T validateData(List<E> req, String httpMethod);

}
