//**************************************************************************************************// 
//																									// 
//	Program/Class/Routine Name	: LabelDictionaryEntity		 										// 
//	Company				        : FINEXCORE Software Solutions										// 
//	Written by				    : Lakshit Sharma													// 
//	Written on				    : 17-Jan-2024														// 
//	Code Review by			    : Code reviewed name												// 
//	Code Review on			    : Review on date in DD-MMM-YYYY									    // 
//	Description				    : Description of the program/class/routine							// 
//																									// 
//**************************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_LABEL_DICTIONARY")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class LabelDictionaryEntity implements Serializable, GenericEntity<LabelDictionaryEntity> {

	private static final long serialVersionUID = 1129546168688539115L;

	@JsonIgnore
	@Transient
	private String busObjectCode = "LAD";

	@Id
	@Column(name = "LAD_RID_LABEL_DICTIONARY", length = 25)
	@JsonProperty("ridLabelDictionary")
	@Schema(name = "ridLabelDictionary", description = "Label Dictionary a system generated id", example = "LAD00000001")
	private String ridLabelDictionary;

	@Column(name = "LAD_RID_BRANCH", length = 25)
	@JsonProperty("ridBranch")
	@Schema(name = "ridBranch", description = "Branch  related to this entity", example = "BRA00000001")
	private String ridBranch;

	@Column(name = "LAD_RID_TIME_REGION", length = 25)
	@JsonProperty("ridTimeRegion")
	@Schema(name = "ridTimeRegion", description = "Time Region RID related to this entity", example = "TG00000001")
	private String ridTimeRegion;

	@Column(name = "LAD_RID_DEPARTMENT", length = 25)
	@JsonProperty("ridDepartment")
	@Schema(name = "ridDepartment", description = "Department RID related to this entity", example = "DEP00000001")
	private String ridDepartment;

	@Column(name = "LAD_RID_MODULE", length = 25)
	@JsonProperty("ridModule")
	@Schema(name = "ridModule", description = "Module RID ", example = "MOD00000001")
	private String ridModule;

	@Column(name = "LAD_RID_SUB_MODULE", length = 25)
	@JsonProperty("ridSubModule")
	@Schema(name = "ridSubModule", description = "Sub Module RID ", example = "SMOD00000001")
	private String ridSubModule;

	@Column(name = "LAD_RID_PRODUCT", length = 10)
	@JsonProperty("ridProduct")
	@Schema(name = "ridProduct", description = "Product RId", example = "PRO00000001")
	private String ridProduct;

	@Column(name = "LAD_RID_SUB_PRODUCT", length = 256)
	@JsonProperty("ridSubProduct")
	@Schema(name = "ridSubProduct", description = "Sub Product RID", example = "SUP00000001")
	private String ridSubProduct;

	@Column(name = "LAD_RID_EVENT", length = 1024)
	@JsonProperty("ridEvent")
	@Schema(name = "ridEvent", description = "Event RID", example = "EVE00000001")
	private String ridEvent;

	@Column(name = "LAD_TXT_FIELD_CODE")
	@JsonProperty("fieldCode")
	@Schema(name = "fieldCode", description = "Field Code", example = "SEC.USR.CRE.TAB1")
	private String fieldCode;

	@Column(name = "LAD_TXT_FIELD_LABEL", length = 10)
	@JsonProperty("fieldLabel")
	@Schema(name = "fieldLabel", description = "Field Label", example = "General")
	private String fieldLabel;

	@Column(name = "LAD_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "LAD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "LAD_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "LAD_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "LAD_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "LAD_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "LAD_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "LAD_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "LAD_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "LAD_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(LabelDictionaryEntity source) {
		this.ridBranch = source.getRidBranch();
		this.ridDepartment = source.getRidDepartment();
		this.ridEvent = source.getRidEvent();
		this.ridModule = source.getRidModule();
		this.ridSubModule = source.getRidSubModule();
		this.ridProduct = source.getRidProduct();
		this.ridSubProduct = source.getRidSubProduct();
		this.ridTimeRegion = source.getRidTimeRegion();
		this.fieldCode = source.getFieldCode();
		this.fieldLabel = source.getFieldLabel();
		this.createUserId = source.getCreateUserId();
		this.createTimeStamp = source.getCreateTimeStamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimeStamp = source.getUpdateTimeStamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();
	}

	@Override
	public String getId() {
		return this.getRidLabelDictionary();
	}

	@Override
	public LabelDictionaryEntity createNewInstance() {
		LabelDictionaryEntity newInstance = new LabelDictionaryEntity();
		newInstance.setRidLabelDictionary(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
