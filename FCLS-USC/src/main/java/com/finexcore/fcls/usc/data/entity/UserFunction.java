//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserFunction								  //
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
import org.hibernate.annotations.UpdateTimestamp;

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_USER_FUNCTIONS")
public class UserFunction implements Serializable, GenericEntity<UserFunction> {

	private static final long serialVersionUID = -2920860268313302194L;

	@Id
	@Column(name = "USF_RID_USER_FUNCTION", length = 25)
	private String userFunctionRid;

	@Column(name = "USF_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "USF_RID_MODULE", length = 25)
	private String moduleRid;

	@Column(name = "USF_RID_SUB_MODULE", length = 25)
	private String subModuleRid;

	@Column(name = "USF_RID_EVENT", length = 25)
	private String eventRid;

	@Column(name = "USF_RID_EVENT_STEP", length = 25)
	private String eventStepRid;

	@Column(name = "USF_CDE_FUNCTION_CODE", length = 36)
	private String functionCode;

	@Column(name = "USF_NME_FUNCTION_NAME", length = 256)
	private String functionName;

	@Column(name = "USF_DSC_FUNCTION_DESC", length = 1024)
	private String functionDescription;

	@Column(name = "USF_CDE_FUNCTION_TYPE", length = 10)
	private String functionType; // 'MODULE', 'SUBMODULE', 'EVENT', 'EVENTSTEP', 'SCREEN', 'TAB','FRAME','BUTTON'

	@Column(name = "USF_RID_PARENT_FUNCTION", length = 25)
	private String parentFunctionRid;

	@Column(name = "USF_IND_PARENT_FUNCTION", length = 1)
	private String isParentFunction;

	@Column(name = "USF_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "USF_IND_CUSTOM", length = 1)
	private String isCustom;

	@Column(name = "USF_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "USF_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "USF_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "USF_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "USF_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "USF_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "USF_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "USF_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "USF_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "USF_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserFunction source) {

		this.configurationRid = source.getConfigurationRid();
		this.moduleRid = source.getModuleRid();
		this.subModuleRid = source.getSubModuleRid();
		this.eventRid = source.getEventRid();
		this.eventStepRid = source.getEventStepRid();

		this.functionCode = source.getFunctionCode();
		this.functionName = source.getFunctionName();
		this.functionDescription = source.getFunctionDescription();
		this.functionType = source.getFunctionType();

		this.parentFunctionRid=source.getParentFunctionRid();
		this.isParentFunction = source.getIsParentFunction();
		this.isActive = source.getIsActive();
		this.isCustom = source.getIsCustom();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getUserFunctionRid();
	}

	@Override
	public UserFunction createNewInstance() {
		UserFunction newInstance = new UserFunction();
		String rid = UniqueIDGenerator.generateID("001", "USF");
		newInstance.setUserFunctionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
