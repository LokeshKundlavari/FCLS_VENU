//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : PasswordPolicy						      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 28 Dec 2023                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  // 
//                                                                                    //  
//************************************************************************************//

package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_PASSWORD_POLICIES")
public class PasswordPolicy implements Serializable, GenericEntity<PasswordPolicy> {

	private static final long serialVersionUID = 3640126175634508389L;

	@Transient
	private String busObjectCode = "PAP";

	@Id
	@Column(name = "PAP_RID_PASSWORD_POLICY", length = 25)
	private String passwordPolicyRid;

	@Column(name = "PAP_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "PAP_NUM_PASSWORD_HISTORY_COUNT", length = 5)
	private int historyCount;

	@Column(name = "PAP_NUM_PASSWORD_MIN_LENGTH", length = 5)
	private int minLength;

	@Column(name = "PAP_NUM_PASSWORD_MAX_LENGTH", length = 5)
	private int maxLength;

	@Column(name = "PAP_NUM_PASSWORD_MIN_RESET_AGE", length = 5)
	private int minResetAge;

	@Column(name = "PAP_NUM_PASSWORD_MAX_INACTIVE_AGE", length = 5)
	private int maxInactiveAge;

	@Column(name = "PAP_TXT_PASSWORD_ALLOWED_SPECIAL_CHAR", length = 1024)
	private String allowedSpecialCharacters;									// #$@ (dont give comma seperated , directly keep the special characters)

	@Column(name = "PAP_IND_PASSWORD_ALLOW_USERNAME", length = 1)
	private String allowUserName;

	@Column(name = "PAP_IND_PASSWORD_ALLOW_REPEATED_CHAR", length = 1)
	private String allowRepeatedCharacters;

	@Column(name = "PAP_IND_PASSWORD_FORCE_UPPER_LOWER", length = 1)
	private String forceUpperLower;

	@Column(name = "PAP_IND_PASSWORD_ALLOW_NUMERIC_CHAR", length = 1)
	private String allowNumericCharacters;

	@Column(name = "PAP_IND_PASSWORD_FORCE_ONE_SPECIAL_CHAR", length = 1)
	private String forceAtleastOneSpecialCharacter;
	
	@Column(name = "PAP_IND_PASSWORD_FORCE_ONE_NUMERIC_CHAR", length = 1)
	private String forceAtleastOneNumericCharacter;

	@Column(name = "PAP_IND_PASSWORD_AUTO_GENERATE", length = 1)
	private String autoGenerate;

	//@G Kishore Kumar - This column is not being used any where , please remove from here and in db both at a time 
	@Column(name = "PAP_NUM_PASSWORD_USER_FAILED_ATTEMPTS", length = 2)
	private int userFailedLoginAttempts;

	@Column(name = "PAP_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "PAP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "PAP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "PAP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "PAP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "PAP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "PAP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "PAP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "PAP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "PAP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "PAP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(PasswordPolicy source) {

		this.configurationRid = source.getConfigurationRid();
		this.historyCount = source.getHistoryCount();
		this.minLength = source.getMinLength();
		this.maxLength = source.getMaxLength();
		this.minResetAge = source.getMinResetAge();
		this.maxInactiveAge = source.getMaxInactiveAge();

		this.allowedSpecialCharacters = source.getAllowedSpecialCharacters();
		this.allowUserName = source.getAllowUserName();
		this.allowRepeatedCharacters = source.getAllowRepeatedCharacters();
		this.forceUpperLower = source.getForceUpperLower();
		this.allowNumericCharacters = source.getAllowNumericCharacters();
		this.forceAtleastOneSpecialCharacter = source.getForceAtleastOneSpecialCharacter();
		this.forceAtleastOneNumericCharacter=source.getForceAtleastOneNumericCharacter();
		this.autoGenerate = source.getAutoGenerate();
		this.userFailedLoginAttempts = source.getUserFailedLoginAttempts();
		this.isActive = source.getIsActive();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP=source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getPasswordPolicyRid();
	}

	@Override
	public PasswordPolicy createNewInstance() {
		PasswordPolicy newInstance = new PasswordPolicy();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setPasswordPolicyRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
