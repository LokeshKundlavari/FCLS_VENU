//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ConfigHeaderController.java                 //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : NA                                          //
//     Code Review by                   : NA                                          //
//     Code Review on                   : 16Dec2023                                   //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.finexcore.fcls.usc.data.entity.ConfigHeader;
import com.finexcore.fcls.usc.repository.GenericRepository;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/config")
@Tag(name = "Configuration APIs", description = "Available endpoints in this controller for testing and documentation")
public class ConfigHeaderController extends GenericController<ConfigHeader> {

	public ConfigHeaderController(GenericRepository<ConfigHeader> repository) {
		super(repository);
	}
	
}
