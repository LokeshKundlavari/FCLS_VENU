//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : GlobalParameter						      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 28 Dec 2023                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_GLOBAL_PARAMETERS")
public class GlobalParameter implements Serializable, GenericEntity<GlobalParameter> {

	private static final long serialVersionUID = -5067891583199707068L;

	@Transient
	private String busObjectCode = "GLP";

	@Id
	@Column(name = "GLP_RID_GLOBAL_PARAMETER", length = 25)
	private String globalParameterRid;

	@Column(name = "GLP_CDE_PARAMETER", length = 10)
	private String parameterCode;

	@Column(name = "GLP_NME_PARAMETER", length = 256)
	private String parameterName;

	@Column(name = "GLP_DSC_PARAMETER", length = 1024)
	private String parameterDescription;

	@Column(name = "GLP_TXT_DEFAULT_VALUE", length = 256)
	private String defaultValue;

	@Column(name = "GLP_RID_MODULE", length = 25)
	private String moduleRid;

	@Column(name = "GLP_RID_CATEGORY", length = 25)
	private String ridCategory;

	@Column(name = "GLP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "GLP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "GLP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "GLP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "GLP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "GLP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "GLP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "GLP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "GLP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "GLP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(GlobalParameter source) {

		this.parameterCode = source.getParameterCode();
		this.parameterName = source.getParameterName();
		this.parameterDescription = source.getParameterDescription();
		this.defaultValue = source.getDefaultValue();
		this.moduleRid = source.getModuleRid();
		this.ridCategory = source.getRidCategory();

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
		return this.getGlobalParameterRid();
	}

	@Override
	public GlobalParameter createNewInstance() {
		GlobalParameter newInstance = new GlobalParameter();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setGlobalParameterRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
