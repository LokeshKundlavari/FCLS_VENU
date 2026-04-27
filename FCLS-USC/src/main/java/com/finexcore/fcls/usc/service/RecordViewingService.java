//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : RecordLockService.java 	                  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 30May2024            						  //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
// 		Description                     : Implementation class where all the business //
//										  logic of that service are implemented       //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finexcore.fcls.usc.data.entity.UsersEntity;
import com.finexcore.fcls.usc.data.model.Response;
import com.finexcore.fcls.usc.data.model.ViewerDetails;
import com.finexcore.fcls.usc.repository.UsersRepository;
import com.finexcore.fcls.usc.utils.CommonUtils;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.MsgID;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordViewingService {

	private final UsersRepository userRepo;
	private final MsgConfigService msgService;

	private final Map<String, Set<String>> recordViewers = new ConcurrentHashMap<>();
	private final Map<String, ViewerDetails> viewerDetails = new ConcurrentHashMap<>();
	private final Map<String, String> ownerUsers = new ConcurrentHashMap<>();

	public Response addUserViewing(String objectRid, String userRid, boolean lock) {
		log.info("startViewing started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Viewer Users");
		List<ViewerDetails> content = new ArrayList<>();
		String ownerRid = "", msgDisplay = "", ownerFlag = "N", ownerUserId = "", ownerFullName = "", fullName = "";
		try {
			if (lock) {
				if (ownerUsers.get(objectRid) == null) {
					synchronized (ownerUsers) {
						ownerUsers.put(objectRid, userRid);
						ownerRid = userRid;
						ownerFlag = "Y";

						Map<String, String> userDetails = getUserDetails(ownerRid);
						if (userDetails != null) {
							ownerUserId = userDetails.keySet().iterator().next();
							ownerFullName = userDetails.get(ownerUserId);
							fullName = ownerFullName;
						}
					}

				} else {

					List<Map.Entry<String, String>> matchingEntries = ownerUsers.entrySet().stream()
							.filter(entry -> entry.getKey().equals(objectRid))
							.collect(Collectors.toList());

					for (Map.Entry<String, String> ownerMatch : matchingEntries) {
						ownerRid = ownerMatch.getValue();
						Map<String, String> userDetails = getUserDetails(ownerRid);
						if (userDetails != null) {
							ownerUserId = userDetails.keySet().iterator().next();
							ownerFullName = userDetails.get(ownerUserId);
						}
						msgDisplay = "Currently locked by user ["+ownerUserId+"] "+ownerFullName;
					}
				}
			}

			ViewerDetails details = ViewerDetails
					.builder().objectRid(objectRid)
					.userRid(userRid)
					.lock(lock)
					.userFullName(fullName)
					.ownerFlag(ownerFlag)
					//.ownerUserRid(ownerRid)
					//.ownerFullName(ownerFullName)
					//.ownerUserId(ownerUserId)
					//.msgDisplay(msgDisplay)
					.build();

			//content.add(details);
			if (!userRid.equals(this.getOwner(objectRid)) || Constants.YES.equals(ownerFlag))
				recordUserViewing(objectRid, userRid, details, true);

			// Adding the recordViewers map to the content list
			for (Map.Entry<String, ViewerDetails> entry : viewerDetails.entrySet()) {
				ViewerDetails viewerDetails = entry.getValue();
				content.add(viewerDetails);
			}
		} catch (Exception e) {
			log.error("Exception occur in startViewing: {}" , e.getMessage());
		}
		log.info("addUserViewing ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	public Response removeUserViewing(String objectRid, String userRid) {
		log.info("stopViewing started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Viewer Users");
		List<ViewerDetails> content = new ArrayList<>();
		try {
			ViewerDetails viewer = ViewerDetails.builder()
					.objectRid(objectRid)
					.userRid(userRid)
					.lock(false)
					.build();
			recordUserViewing(objectRid, userRid, viewer, false);
			content.add(viewer);
		} catch (Exception e) {
			log.error("Exception occur in stopViewing: {}" , e.getMessage());
		}
		log.info("stopViewing ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	public void recordUserViewing(String objectRid, String userRid, ViewerDetails viewer, boolean toAdd) {
		if (StringUtils.isNotBlank(userRid)) {
			if (toAdd) {
				viewerDetails.put(userRid, viewer);
				recordViewers.computeIfAbsent(objectRid, k -> ConcurrentHashMap.newKeySet()).add(userRid);
				System.out.println("New viewer: " + userRid + " for objectRid " + objectRid);
				log.info("New viewer: {} for objectRid {}", userRid, objectRid);
			} else {
				synchronized (recordViewers) {
					boolean wasRemoved = false;
					Set<String> viewers = recordViewers.get(objectRid);
					if (viewers != null) {
						viewers.remove(userRid);
						if (viewers.isEmpty()) {
							recordViewers.remove(objectRid);
							wasRemoved = true;
						}
					}
					ownerUsers.remove(objectRid, userRid);
					viewerDetails.remove(userRid, viewer);

					if (wasRemoved) {
						System.out.println("Viewer removed: " + userRid + " for objectRid " + objectRid);
						log.info("Viewer removed: {} for objectRid {}", userRid, objectRid);
					} else {
						System.out.println("No viewer found for removal with userRid: " + userRid + " and objectRid " + objectRid);
						log.info("No viewer found for removal with userRid: {} and objectRid {}", userRid, objectRid);
					}
				}
			}
		}
		System.out.println("Updated viewing users: " + getAllViewingUsers());
	}

	public Response getViewerUsers(Object objectRid) {
		log.info("getUserViewing started..");
		String msg = msgService.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "Viewer Users");
		List<ViewerDetails> content = new ArrayList<>();
		try {
			ObjectMapper mapper = new ObjectMapper();
			String strReqJson = mapper.writeValueAsString(objectRid);
			ViewerDetails reqData = mapper.readValue(strReqJson, ViewerDetails.class);
			System.out.println("reqData: " + reqData);

			if (reqData != null && reqData.getObjectRid() != null) {
				Set<String> viewers = recordViewers.getOrDefault(reqData.getObjectRid(), Collections.emptySet());
				for (String viewerRid : viewers) {
					ViewerDetails details = viewerDetails.getOrDefault(viewerRid, reqData);

					String fullName = "";
					if (details != null && StringUtils.isNotEmpty(details.getUserFullName())) {
						fullName = details.getUserFullName();
					} else {
						details = reqData;
						try {
							Optional<UsersEntity> user = userRepo.findById(viewerRid);
							if (user.isPresent())
								fullName = user.get().getUserFirstName() + " " + user.get().getUserLastName();
						} catch (Exception e) {
							log.error("Exception occur in fetching User: {}", e.getMessage());
						}
					}

					content.add(ViewerDetails.builder()
							.objectRid(details.getObjectRid())
							.userRid(viewerRid)
							.userFullName(fullName)
							.lock(details.isLock())
							.ownerFlag(details.getOwnerFlag())
//							.ownerUserRid(details.getOwnerUserRid())
//							.ownerUserId(details.getOwnerUserId())
//							.ownerFullName(details.getOwnerFullName())
//							.msgDisplay(details.getMsgDisplay())
							.build());
				}
			}
		} catch (Exception e) {
			log.error("Exception error occur: {}", e.getMessage());
		}
		log.info("getData ended..");
		return CommonUtils.successResponseList(msg, content);
	}

	@SneakyThrows
	public Response getAllViewingUsers() {
		return CommonUtils.successResponseList(msgService
				.getMsgWithSingleParam(MsgID.SM_MSG_ID_49, "All Viewer Users"),
				Collections.singletonList(recordViewers));
	}

	public String getOwner(String objectRid) {
		return ownerUsers.get(objectRid);
	}

	public Map<String, String> getUserDetails(String userRid) {
		Map<String, String> userDetails = new HashMap<>();
		String userId = "", userFullName = "";
		try {
			Optional<UsersEntity> owner = userRepo.findById(userRid);
			if (owner.isPresent()) {
				UsersEntity own = owner.get();
				userId = own.getUserId();
				userFullName = own.getUserFirstName() + " " + own.getUserLastName();
			}
			userDetails.put(userId, userFullName);
		} catch (Exception e) {
			log.error("Exception occur in fetching User Owner: {}", e.getMessage());
		}
		return userDetails;
	}

}