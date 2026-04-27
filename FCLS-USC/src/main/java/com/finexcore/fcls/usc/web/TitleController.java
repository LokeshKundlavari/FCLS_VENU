//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : TitleController							  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023	                                  //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.Title;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.TitleService;

@CrossOrigin(origins = "*")
@RequestMapping("/title")
@RestController
public class TitleController extends GenericController<Title> {

	private final TitleService titleService;

	public TitleController(GenericRepository<Title> repository, TitleService titleService) {
		super(repository);
		this.titleService = titleService;
	}

	@PostMapping("/create")
	public ResponseEntity<Response> createTitles(@RequestBody Object titles) {
		return ResponseEntity.ok().body(this.titleService.createTitles(titles));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> activateOrInactivateTitle(@RequestBody Object object) {
		return ResponseEntity.ok().body(this.titleService.activateOrInactivateTitle(object));
	}

	@PostMapping("/getAllTiles")
	public ResponseEntity<Response> getAllTitles(@RequestBody Object filterType) {
		return ResponseEntity.ok().body(this.titleService.getAllTitles(filterType));
	}

}
