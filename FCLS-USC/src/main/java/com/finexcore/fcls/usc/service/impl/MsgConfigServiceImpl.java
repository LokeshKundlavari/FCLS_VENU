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
package com.finexcore.fcls.usc.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.finexcore.fcls.usc.config.MessageConfig;
import com.finexcore.fcls.usc.data.entity.ConfigMessages;
import com.finexcore.fcls.usc.data.model.MsgConfigParam;
import com.finexcore.fcls.usc.data.model.MsgConfigRequest;
import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.repository.MsgConfigRepo;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class MsgConfigServiceImpl implements MsgConfigService {

	private final MsgConfigRepo repo;
	private final MessageConfig msgConfig;
	private final ApplicationContext context;
	private final DefaultListableBeanFactory beanFactory;
	private final IpInformationImpl ipInfo;

	//FIXME @Charm: Important note, to change the approach that instead of
	// using this {{0}} as parameter to use the %s (incremental) for
	// the parameter handling and put the value as String format.
	// Example:
	// String messageDisplay = "Error occur due to %s. Please check.";
	// messageDisplay = String.format(messageDisplay, "Format Issue");

	/**
	 * Description: This method get all the message config through bean and not in
	 * db
	 **/
	@Override
	public List<ConfigMessages> getAllMessage() {
		return msgConfig.getAllMsgConfig();
	}

	/**
	 * Description: This method is to be called by every module to get the message
	 * by passing the id and parameter.
	 * 
	 **/
	@Override
	public String getMessage(String msgId, List<MsgConfigParam> params) {
		String strDesc = "";
		try {
			ConfigMessages confMsg = msgConfig.getAllMsgConfig().stream()
					.filter(m -> m.getMsgCodeId().equalsIgnoreCase(msgId)).findAny().orElse(null);

			if (confMsg == null)
				return Constants.FAIL;

			strDesc = confMsg.getMsgDisplay();
			if (params != null && !params.isEmpty()) {
				for (MsgConfigParam param : params) {
					String strDescTemp = strDesc;
					String strParamId = Constants.MSGCONFIG_PARAM_PREFIX + param.getId()
							+ Constants.MSGCONFIG_PARAM_SUFFIX;

					if (strDescTemp.contains(strParamId)) {
						strDesc = strDescTemp.replace(strParamId, param.getParam());
						log.info("Message Display: " + strDesc);
					}
				}
			}
		} catch (Exception e) {
			log.error("Exception error in getMessageById-message: " + e.getMessage());
		}
		return strDesc;
	}

	/**
	 * Description: This method is to be called by every module to get the message
	 * by passing the id and parameter via API Call.
	 * 
	 **/
	@Override
	public MsgConfigResponse getMessageByID(String msgId, MsgConfigRequest req) {
		MsgConfigResponse resp = new MsgConfigResponse();
		resp.setStatus(Constants.FAIL);
		try {
			ConfigMessages confMsg = msgConfig.getAllMsgConfig().stream()
					.filter(m -> m.getMsgCodeId().equalsIgnoreCase(msgId)).findAny().orElse(null);

			if (confMsg == null)
				return resp;

			String strDesc = confMsg.getMsgDisplay();
			if (req.getParams() != null) {
				for (MsgConfigParam param : req.getParams()) {
					String strDescTemp = strDesc;
					String strParamId = Constants.MSGCONFIG_PARAM_PREFIX + param.getId()
							+ Constants.MSGCONFIG_PARAM_SUFFIX;

					if (strDescTemp.contains(strParamId)) {
						strDesc = strDescTemp.replace(strParamId, param.getParam());
						log.info("Message Display: " + strDesc);
					}
				}
			}

			resp.setStatus(Constants.SUCCESS);
			resp.setId(msgId);
			resp.setDesc(strDesc);
			resp.setMsgType(confMsg.getMsgType());
		} catch (Exception e) {
			log.error("Exception error in getMessageById-message: " + e.getMessage());
		}
		return resp;
	}
	
	@Override
	public MsgConfigResponse getMessageByIdSingleParam(String msgId, String param) {
		MsgConfigResponse resp = new MsgConfigResponse();
		resp.setStatus(Constants.FAIL);
		try {
			MsgConfigRequest req = new MsgConfigRequest();
			List<MsgConfigParam> params = new ArrayList<>();
			MsgConfigParam configParam = new MsgConfigParam();
			configParam.setId("0");
			configParam.setParam(param);
			params.add(configParam);
			req.setParams(params);			
			return getMessageByID(msgId, StringUtils.isBlank(param) ? null : req);
		} catch (Exception e) {
			log.error("Exception error in getMessageByIdSingleParam-message: " + e.getMessage());
		}
		return resp;
	}
	
	/**
	 * Description: Method will return the Message Display based on Message ID
	 **/
	public String getMsgDisplay(String msgId) {
		try {
			return msgConfig.getAllMsgConfig().stream().filter(m -> m.getMsgCodeId().equalsIgnoreCase(msgId)).findAny()
					.orElse(null).getMsgDisplay();
		} catch (Exception e) {
			log.error("Exception error in getConfigMessage-message: " + e.getMessage());
		}
		return "";
	}
	
	public MsgConfigResponse getMsgDisplayWithOutParam(String msgId) {
		MsgConfigResponse resp = new MsgConfigResponse();
		resp.setStatus(Constants.FAIL);
		try {
			ConfigMessages configMessage = msgConfig.getAllMsgConfig().stream()
					.filter(m -> m.getMsgCodeId().equalsIgnoreCase(msgId)).findAny().orElse(null);
			String strDesc = configMessage.getMsgDisplay();
			resp.setStatus(Constants.SUCCESS);
			resp.setId(msgId);
			resp.setDesc(strDesc);
			resp.setMsgType(configMessage.getMsgType());
			
		} catch (Exception e) {
			log.error("Exception error in getConfigMessage-message: " + e.getMessage());
		}
		return resp;
	}

	@Override
	public String msgWithSingleParam(String msg, String param) {
		String finalDesc = "";
		try {
			String strParamId = Constants.MSGCONFIG_DEFAULT_PARAM;
			if (msg.contains(strParamId)) {
				finalDesc = msg.replace(strParamId, param);
				log.info("Message Display: " + finalDesc);
			}
		} catch (Exception e) {
			log.error("Exception error in contructParamMsg-message: " + e.getMessage());
		}
		return finalDesc;
	}

	public String getMsgWithSingleParam(String msgId, String param) {
		try {
			String msg = msgConfig.getAllMsgConfig().stream().filter(m -> m.getMsgCodeId().equalsIgnoreCase(msgId))
					.findAny().orElse(null).getMsgDisplay();
			return msgWithSingleParam(msg, param);
		} catch (Exception e) {
			log.error("Exception error in getConfigMessage-message: " + e.getMessage());
		}
		return "";
	}

	//FIXME: Implemented by previous developer to use the new approach based on loop and remove this.
	@Override
	public MsgConfigResponse getMessageByIdDoubleParam(String msgId, String param1, String param2) {
		MsgConfigResponse resp = new MsgConfigResponse();
		resp.setStatus(Constants.FAIL);
		try {
			MsgConfigRequest req = new MsgConfigRequest();
			List<MsgConfigParam> params = new ArrayList<>();
			MsgConfigParam configParam1 = new MsgConfigParam();
			MsgConfigParam configParam2 = new MsgConfigParam();
			configParam1.setId("0");
			configParam1.setParam(param1);
			configParam2.setId("1");
			configParam2.setParam(param2);
			params.add(configParam1);
			params.add(configParam2);
			req.setParams(params);
			
			return getMessageByID(msgId, req);
		} catch (Exception e) {
			log.error("Exception error in getMessageByIdSingleParam-message: " + e.getMessage());
		}
		return resp;
	}
	
	/**
	 * Description: This method will reload the bean and get the latest data
	 **/
	@Override
	public String reload() {
		try {
			MessageConfig contextBean = (MessageConfig) context.getBean(Constants.MSGCONFIG_NAME);
			beanFactory.destroySingleton(Constants.MSGCONFIG_BEAN);
			log.info("Compare beans: " + msgConfig.getAllMsgConfig()
					+ "\n =================================================" + contextBean.getAllMsgConfig());
			return Constants.SUCCESSFUL;
		} catch (Exception e) {
			log.error("Exception error in reload-message: " + e.getMessage());
			e.printStackTrace();
		}
		return "Failed to reload.";
	}

	/**
	 * Description: This method is to add message in message config table
	 **/
	@Override
	public ConfigMessages addMessage(ConfigMessages entity) {
		entity.setMsgRid(UniqueIDGenerator.generateID(Constants.RID_CONFIG, entity.getBusObjectCode()));

		entity.setCreateCountry(ipInfo.getCountry(entity.getCreateIP()));
		entity.setCreateIP(ipInfo.getIpAddress(entity.getCreateIP()));
		entity.setCreateLocation(ipInfo.getLocation(entity.getCreateIP()));
		entity.setUpdateCountry(ipInfo.getCountry(entity.getCreateIP()));
		entity.setUpdateIP(ipInfo.getIpAddress(entity.getCreateIP()));
		entity.setUpdateLocation(ipInfo.getLocation(entity.getCreateIP()));
		ConfigMessages resp = repo.save(entity);
		reload();
		return resp;
	}

	/**
	 * Description: This method is to update message in message config table
	 **/
	@Override
	public ConfigMessages updateMessage(ConfigMessages entity) {
		entity.setUpdateCountry(ipInfo.getCountry(entity.getCreateIP()));
		entity.setUpdateIP(ipInfo.getIpAddress(entity.getCreateIP()));
		entity.setUpdateLocation(ipInfo.getLocation(entity.getCreateIP()));
		ConfigMessages resp = repo.save(entity);
		reload();
		return resp;
	}

	//FIXME: Implemented by previous developer to use the new approach based on loop and remove this.
	@Override
	public MsgConfigResponse getMessageByIdFourParam(String msgId, String param1, String param2) {

		MsgConfigResponse resp = new MsgConfigResponse();
		resp.setStatus(Constants.FAIL);
		try {
			MsgConfigRequest req = new MsgConfigRequest();
			List<MsgConfigParam> params = new ArrayList<>();
			MsgConfigParam configParam1 = new MsgConfigParam();
			MsgConfigParam configParam2 = new MsgConfigParam();
			MsgConfigParam configParam3 = new MsgConfigParam();
			MsgConfigParam configParam4 = new MsgConfigParam();
			configParam1.setId("0");
			configParam1.setParam(param1);
			configParam2.setId("1");
			configParam2.setParam(param2);
			configParam3.setId("2");
			configParam3.setParam(param1);
			configParam4.setId("3");
			configParam4.setParam(param2);
			params.add(configParam1);
			params.add(configParam2);
			params.add(configParam3);
			params.add(configParam4);
			req.setParams(params);
			
			return getMessageByID(msgId, req);
		} catch (Exception e) {
			log.error("Exception error in getMessageByIdSingleParam-message: " + e.getMessage());
		}
		return resp;
	
	}

}
