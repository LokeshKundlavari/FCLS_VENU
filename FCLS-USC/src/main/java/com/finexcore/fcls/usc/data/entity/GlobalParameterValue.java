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
@Table(name = "TLS_GLOBAL_PARAMETER_VALUES")
public class GlobalParameterValue implements Serializable, GenericEntity<GlobalParameterValue> {

	private static final long serialVersionUID = 1L;

	@Transient
	private String busObjectCode = "GPV";

	@Id
	@Column(name = "GPV_RID_GLOBAL_PARAMETER_VALUE", length = 25)
	private String globalParameterValueRid;

	@Column(name = "GPV_RID_GLOBAL_PARAMETER", length = 25)
	private String globalParameterRid;

	@Column(name = "GPV_RID_BRANCH", length = 25)
	private String branchRid;

	@Column(name = "GPV_IND_APPLIES_ALL_BRANCHES", length = 1)
	private String applyAllBranches;
	
	@Column(name = "GPV_TXT_PARAMETER_VALUE", length = 256)
	private String customValue;

	@Column(name = "GPV_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "GPV_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "GPV_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "GPV_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "GPV_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "GPV_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "GPV_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "GPV_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "GPV_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "GPV_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(GlobalParameterValue source) {

		this.globalParameterRid = source.getGlobalParameterRid();
		this.branchRid = source.getBranchRid();
		this.applyAllBranches = source.getApplyAllBranches();
		this.customValue=source.getCustomValue();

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
		return this.getGlobalParameterValueRid();
	}

	@Override
	public GlobalParameterValue createNewInstance() {

		GlobalParameterValue newInstance = new GlobalParameterValue();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setGlobalParameterValueRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
