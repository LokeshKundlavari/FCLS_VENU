//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FaxController.java                          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Charm Bautista                              //
//     Written on                       : 19Sept2024                                  //
//     Code Review by                   : NA                                          //
//     Code Review on                   : NA              		                      //
//     Description                      : Controller class where it declares all the  //
//										  available API end-points                    //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.web;

import com.finexcore.fcls.usc.data.entity.FaxRequest;
import com.finexcore.fcls.usc.service.FaxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/fax")
public class FaxController {

    @Autowired
    private FaxService faxService;

    @GetMapping("/test")
    public ResponseEntity<String> okResponse() {
        return new ResponseEntity<>("Fax service is up.", HttpStatus.OK);
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendFax(@RequestBody FaxRequest faxRequest) {
        return ResponseEntity.ok(faxService.sendFax(faxRequest));
    }

}
