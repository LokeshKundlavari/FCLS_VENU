//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : FaxServiceImpl.java                         //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 19Sept2024         						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service.impl;

import com.finexcore.fcls.usc.config.FaxConfig;
import com.finexcore.fcls.usc.data.entity.FaxRequest;
import com.finexcore.fcls.usc.data.entity.FaxSendJobsRecipientsRequest;
import com.finexcore.fcls.usc.data.entity.FaxSendJobsRequest;
import com.finexcore.fcls.usc.service.FaxService;
import com.finexcore.fcls.usc.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class FaxServiceImpl implements FaxService {

    private final RestTemplate restTemplate;

    private final FaxConfig config;

    public String sendFax(FaxRequest faxReq) {
        String resp = Constants.SUCCESSFUL;
        List<String> attachmentUrls = new ArrayList<>();
        List<FaxSendJobsRecipientsRequest> recipients = new ArrayList<>();
        try {
            FaxSendJobsRequest sendJobsReq = new FaxSendJobsRequest();
            FaxSendJobsRecipientsRequest recipientReq = new FaxSendJobsRecipientsRequest();
            recipientReq.setName(faxReq.getRecipientName());
            String faxNum = faxReq.getRecipientFaxNumber() != null
                    ? faxReq.getRecipientFaxNumber() : config.getFaxNumber();
            recipientReq.setDestination(faxNum);
            recipients.add(recipientReq);
            sendJobsReq.setRecipients(recipients);

            //Get the Attachments URLs by uploading files to Fax external service
            for (String fileAttach : faxReq.getAttachments()) {
                String response = uploadPdfFile(fileAttach);

                if (response != null && !response.toLowerCase()
                        .contains(config.getRespErrorKeyWord().toLowerCase())) {
                    attachmentUrls.add(response);
                } else {
                    resp = response;
                    break;
                }
            }
            sendJobsReq.setAttachmentUrls(attachmentUrls);

            //Send jobs to Fax external service
            if (Constants.SUCCESSFUL.equals(resp))
                resp = callSendJobs(sendJobsReq);

        } catch (Exception e) {
            resp = "Error occurred in sendFax: " + e.getMessage();
        }
        return resp;
    }

    public String callSendJobs(FaxSendJobsRequest sendJobsReq) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Add Basic Authentication header
            if (Constants.YES.equals(config.getAuthorizationEnable())) {
                String auth = config.getUserName() + ":" + config.getPassword();
                //String encodedAuth = Base64Utils.encodeToString(auth.getBytes());
                String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
                headers.set("Authorization", "Basic " + encodedAuth);
            }

            // Create the request entity with headers and body
            HttpEntity<FaxSendJobsRequest> requestEntity =
                    new HttpEntity<>(sendJobsReq, headers);

            ResponseEntity<String> response = restTemplate.exchange(config.getUrlSendJobs(),
                    HttpMethod.POST, requestEntity, String.class);

            // Handle the response
            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            } else {
                return "Failed to send fax. Status code: " + response.getStatusCode();
            }
        } catch (Exception e) {
            return "Error occurred while sending fax: " + e.getMessage();
        }
    }

    public String uploadPdfFile(String fileName) {
        try {
            String faxFilePath = config.getAttachmentPath() + fileName;

            //Revert the changes for the Portrait
            //String sourceFilePath = config.getFileSourcePath() + fileName;
            //String faxFilePath = config.getAttachmentPath() + fileName;
            //pdfPortrait(sourceFilePath, faxFilePath); //Make the PDF file Portrait

            // Construct the full file path
            File pdfFile = new File(faxFilePath);

            // Create HttpHeaders
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // Add Basic Authentication header
            if ("Y".equals(config.getAuthorizationEnable())) {
                String auth = config.getUserName() + ":" + config.getPassword();
                //String encodedAuth = Base64Utils.encodeToString(auth.getBytes());
                String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
                headers.set("Authorization", "Basic " + encodedAuth);
            }

            // Create multipart request body using MultipartBodyBuilder
            MultipartBodyBuilder multipartBodyBuilder = new MultipartBodyBuilder();
            multipartBodyBuilder.part("file", new FileSystemResource(pdfFile))
                    .header("Content-Disposition",
                            "form-data; name=file; filename=" + pdfFile.getName());

            // Build the request entity
            HttpEntity<?> requestEntity = new HttpEntity<>(multipartBodyBuilder.build(), headers);

            // Make the POST request to upload the PDF file
            ResponseEntity<String> response = restTemplate.exchange(config.getUrlAttachments(),
                    HttpMethod.POST, requestEntity, String.class);

            // Handle the response
            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();

                // Check if the response contains the error key word
                if (responseBody != null
                        && !responseBody.toLowerCase().contains(config.getRespErrorKeyWord().toLowerCase())) {
                    return responseBody;
                } else {
                    return "File uploaded, but response is invalid: " + responseBody;
                }
            } else {
                return "Failed to upload file. Status code: " + response.getStatusCode();
            }
        } catch (Exception e) {
            return "Error occurred during file upload: " + e.getMessage();
        }
    }

      //Revert the changes for the Portrait. To enable this, enable the POM layout lib. @Charm 2024Oct15
//    public void pdfPortrait(String sourceFilePath, String destFilePath) {
//        try {
//            // Initialize PdfReader to read the existing PDF
//            PdfDocument pdfDoc = new PdfDocument(new PdfReader(sourceFilePath), new PdfWriter(destFilePath));
//
//            // Define the portrait page size (A4 size used here)
//            PageSize portraitSize = PageSize.A4;
//
//            // Iterate over all the pages in the document
//            for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
//                // Get the current page
//                PdfPage page = pdfDoc.getPage(i);
//                Rectangle originalSize = page.getPageSize();
//
//                // Change the page size to portrait
//                page.setMediaBox(portraitSize);
//
//                // Calculate the scaling factor to fit the content into the portrait page
//                float scaleX = portraitSize.getWidth() / originalSize.getWidth();
//                float scaleY = portraitSize.getHeight() / originalSize.getHeight();
//                float scaleFactor = Math.min(scaleX, scaleY); // Use the smallest factor to ensure everything fits
//
//                // Apply scaling to the page content
//                PdfCanvas canvas = new PdfCanvas(page.newContentStreamBefore(), page.getResources(), pdfDoc);
//                canvas.concatMatrix(scaleFactor, 0, 0, scaleFactor, 0, 0);  // Scale the content
//
//                // Optionally, you can also center the content if needed
//                float offsetX = (portraitSize.getWidth() - originalSize.getWidth() * scaleFactor) / 2;
//                float offsetY = (portraitSize.getHeight() - originalSize.getHeight() * scaleFactor) / 2;
//                canvas.concatMatrix(1, 0, 0, 1, offsetX, offsetY);  // Move content to center
//
//            }
//
//            pdfDoc.close();
//
//            log.info("PDF modified to portrait successfully at: {}", destFilePath);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

}