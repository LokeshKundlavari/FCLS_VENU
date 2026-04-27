//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : ReferenceHistoryServiceImpl				  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Lakshit Sharma                              //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.service.ReferenceHistoryService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ReferenceHistoryServiceImpl implements ReferenceHistoryService {

}
