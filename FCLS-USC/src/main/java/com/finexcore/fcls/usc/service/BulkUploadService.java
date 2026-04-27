//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : BulkUploadService				              //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Raudha Ahmed                                //
//		Written on                      : 20 Dec 2023                                 //
//		Code Review by                  : Charm Bautista                     		  //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Collection of methods/functions of service  //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service;

import org.springframework.web.multipart.MultipartFile;

import com.finexcore.fcls.usc.data.model.Response;

public interface BulkUploadService {
	Response uploadFile(MultipartFile filePath, Object object);
}
