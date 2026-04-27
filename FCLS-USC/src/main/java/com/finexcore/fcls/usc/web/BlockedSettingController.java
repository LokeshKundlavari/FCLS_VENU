//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BlockedSettingController			          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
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

import com.finexcore.fcls.usc.data.entity.BlockedSetting;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.repository.GenericRepository;
import com.finexcore.fcls.usc.service.BlockedSettingService;

@CrossOrigin(origins = "*")
@RequestMapping("/blockedSetting")
@RestController
public class BlockedSettingController extends GenericController<BlockedSetting> {

	private final BlockedSettingService blockedSettingService;

	public BlockedSettingController(GenericRepository<BlockedSetting> repository,
			BlockedSettingService blockedSettingService) {
		super(repository);
		this.blockedSettingService = blockedSettingService;
	}

	@PostMapping("/createBlockedSettings")
	public ResponseEntity<Response> create(@RequestBody Object blockedSettings) {
		return ResponseEntity.ok(blockedSettingService.createBlockedSetting(blockedSettings));

	}

	@PostMapping("/getAll")
	public ResponseEntity<Response> fetchBlockedSettings(@RequestBody(required = false) Object filterType) {
		return ResponseEntity.ok(this.blockedSettingService.getBlockedSettings(filterType));
	}

	@PostMapping("/actOrInact")
	public ResponseEntity<Response> updateBlockedSettings(@RequestBody Object blockedsettingReq) {
		return ResponseEntity.ok(this.blockedSettingService.activateOrInactivateBlockedSettings(blockedsettingReq));
	}

}
