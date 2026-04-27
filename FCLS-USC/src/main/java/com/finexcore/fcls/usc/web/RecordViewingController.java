//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RecordViewingController.java               //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : 27May2024                                   //
//     Code Review by                   : NA                                          //
//     Code Review on                   : NA                                          //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.ViewerDetails;
import com.finexcore.fcls.usc.service.RecordViewingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Viewing Session APIs", description = "Available endpoints in this controller for testing and documentation")
public class RecordViewingController {

	private final RecordViewingService service;

    public RecordViewingController(RecordViewingService service) {
        this.service = service;
    }

	//To add the user who is currently viewing the specific Object RID
    @MessageMapping("/viewing/start")
	@SendTo("/topic/viewing")
	public Response startViewing(ViewerDetails req) {
		return service.addUserViewing(req.getObjectRid(), req.getUserRid(), req.isLock());
	}

	//To remove the user to that specific object RID
	@MessageMapping("/viewing/stop")
	@SendTo("/topic/viewing")
	public Response stopViewing(ViewerDetails notification) {
		return service.removeUserViewing(notification.getObjectRid(), notification.getUserRid());
	}

	//To fetch all the users who are viewing in same object RID
	@PostMapping(value = "/viewing/objectUsers")
	public Response getViewerUsers(@RequestBody Object objectRid) {
		return service.getViewerUsers(objectRid);
	}

	//To fetch all the users that currently viewing any Object RID
	@PostMapping("/viewing/users")
	public Response getAllViewingUsers() {
		return service.getAllViewingUsers();
	}

}