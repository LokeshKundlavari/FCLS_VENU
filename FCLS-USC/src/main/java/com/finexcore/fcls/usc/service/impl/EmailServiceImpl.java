//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EmailServiceImpl							  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : G Kishore Kumar                             //
//		Written on                      : 18Dec2023            						  //
//      Code Review by                  : Charm Bautista                   		      //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//

package com.finexcore.fcls.usc.service.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import com.finexcore.fcls.usc.data.model.MsgConfigResponse;
import com.finexcore.fcls.usc.service.EmailService;
import com.finexcore.fcls.usc.service.MsgConfigService;
import com.finexcore.fcls.usc.utils.MsgID;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

	private final JavaMailSender mailSender;
	private final Configuration config;
	private final MsgConfigService msgService;
	
	@Value("${support.appEmail}")
	private String appEmail;
	
	@Value("${support.displayName}")
	private String displayName;

	@Override
	public String sendMultipleEmails(Map<String, Object> model, String templateName, List<String> toEmails,
			List<String> bccEmails,String subject) {
		MimeMessage message = mailSender.createMimeMessage();

		try {

			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			Template t = config.getTemplate(templateName);
			String html = FreeMarkerTemplateUtils.processTemplateIntoString(t, model);

			String[] toRecipients =toEmails.toArray(new String[0]);
			helper.setTo(toRecipients);

			String[] bccRecipients = bccEmails.toArray(new String[0]);
			helper.setCc(bccRecipients);
			helper.setText(html, true);
			helper.setSubject(subject);
			helper.setFrom(appEmail, displayName);
			mailSender.send(message);
			log.info("Sent");
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Mails sent");	
			log.info(msgConfig.getDesc());
			return msgConfig.getDesc();
		} catch (MessagingException | IOException | TemplateException e) {
			log.error("Error" + e.getStackTrace());
			return e.getMessage();
		}

	}

	@Override
	public String sendMail(Map<String, Object> model, String templateName, String toEmail,String subject) {
		MimeMessage message = mailSender.createMimeMessage();

		try {
			MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name());
			Template t = config.getTemplate(templateName);
			String html = FreeMarkerTemplateUtils.processTemplateIntoString(t, model);
			helper.setTo(toEmail);
			helper.setText(html, true);
			helper.setSubject(subject);
			helper.setFrom(appEmail, displayName);
			mailSender.send(message);
			MsgConfigResponse msgConfig = msgService.getMessageByIdSingleParam(MsgID.SM_MSG_ID_51, "Mail sent");	
			log.info(msgConfig.getDesc());
			return msgConfig.getDesc();
		} catch (Exception e) {
			log.error("Error Localized Message : "+e.getLocalizedMessage());
			log.error("Exception is: ", e);
			
			return e.getMessage();
		}
	}

}
