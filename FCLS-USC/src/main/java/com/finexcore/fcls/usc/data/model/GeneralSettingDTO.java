package com.finexcore.fcls.usc.data.model;

import java.util.ArrayList;
import java.util.List;

import com.finexcore.fcls.usc.data.entity.BlockedSetting;
import com.finexcore.fcls.usc.data.entity.PasswordPolicy;
import com.finexcore.fcls.usc.data.entity.SuperAdminSetting;
import com.finexcore.fcls.usc.data.entity.UserSetting;

import lombok.Data;

@Data
public class GeneralSettingDTO {

	private PasswordPolicy passwordPolicy;
	private UserSetting userSetting;
	private SuperAdminSetting superAdminSetting;
	private List<BlockedSetting> blockedSettings=new ArrayList<>();
	private List<RestrictedPasswordEnquireDTO> restrictedPasswordsInquireData=new ArrayList<>();
}
