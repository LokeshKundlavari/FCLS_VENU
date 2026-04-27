//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RestrictedPasswordRepository				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.repository;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.RestrictedPassword;

public interface RestrictedPasswordRepository extends GenericRepository<RestrictedPassword> {

	List<RestrictedPassword> findByIsActive(String value);

	List<RestrictedPassword> findByParentRidIsNull();

	RestrictedPassword findByIsActiveAndParentRidIsNull(String value);

}
