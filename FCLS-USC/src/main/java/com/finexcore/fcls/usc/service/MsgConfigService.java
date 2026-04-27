//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : MsgConfigService                            //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm B.                                    //
//		Written on                      : August2023                                  //
//		Code Review by                  : (Code reviewed name)                        //
//		Code Review on                  : (Review on date)                            //
//		Description                     : Message Config Service to perform the logic //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.data.entity.ConfigMessages;
import com.finexcore.fcls.usc.data.model.MsgConfigParam;
import com.finexcore.fcls.usc.data.model.MsgConfigRequest;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;


public interface MsgConfigService {

	public String getMessage(String msgId, List<MsgConfigParam> params);

	public String getMsgDisplay(String msgId);

	public String msgWithSingleParam(String msg, String param);

	public String getMsgWithSingleParam(String msgId, String param);
	
	public List<ConfigMessages> getAllMessage();

	public String reload();

	public ConfigMessages addMessage(ConfigMessages entity);

	public ConfigMessages updateMessage(ConfigMessages entity);

	public MsgConfigResponse getMessageByID(String msgId, MsgConfigRequest req);
	
	public MsgConfigResponse getMessageByIdSingleParam(String msgId, String param);
	
	public MsgConfigResponse getMessageByIdDoubleParam(String msgId, String param1, String param2);

	public MsgConfigResponse getMessageByIdFourParam(String msgId, String param1, String param2);
	
	public MsgConfigResponse getMsgDisplayWithOutParam(String msgId);

	
}
