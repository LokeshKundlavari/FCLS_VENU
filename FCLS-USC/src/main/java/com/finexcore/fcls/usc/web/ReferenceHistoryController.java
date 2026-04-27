//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ReferenceHistoryController			      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Lakshit Sharma                              //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.web;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.ReferenceHistoryEntity;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.ReferenceHistoryService;

@CrossOrigin(origins = "*")
@RequestMapping("/referenceHistory")
@RestController
public class ReferenceHistoryController extends GenericController<ReferenceHistoryEntity>  {
	
	private final ReferenceHistoryService referenceHistoryService;

	public ReferenceHistoryController(GenericRepository<ReferenceHistoryEntity> repository,
			ReferenceHistoryService referenceHistoryService) {
		super(repository);
		this.referenceHistoryService = referenceHistoryService;
	}
}
