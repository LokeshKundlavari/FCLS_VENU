//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ApplicationEndpointRepository               //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                        	  //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Database transaction for this entity        //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.repository;

import org.springframework.stereotype.Repository;

import com.finexcore.fcls.usc.data.entity.ApplicationEndpoint;

@Repository
public interface ApplicationEndpointRepository extends GenericRepository<ApplicationEndpoint> {
	
	ApplicationEndpoint findByEndpointCode(String endpointCode);

}
