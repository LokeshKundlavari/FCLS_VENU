//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FclsUscApplication.java                     //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Product Development2 Team                                //
//     Written on                       : NA                                          //
//     Code Review by                   : NA                                          //
//     Code Review on                   : 17Jan2024                                   //
//     Description                      : FCLS-USC (User, Security, Configuration)    //
//										  This application have the main services and //
//										  will deploy the UI for the platform.		  //
//										  This class can use as runner, to run the    //
//										  application in local machine.				  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FclsUscApplication {

	public static void main(String[] args) {
		SpringApplication.run(FclsUscApplication.class, args);
	}

}