//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : CurrencyRepository.java               	  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 24April2024           					  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.repository;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.Currency;

@Repository
public interface CurrencyRepository extends GenericRepository<Currency> {
	
}