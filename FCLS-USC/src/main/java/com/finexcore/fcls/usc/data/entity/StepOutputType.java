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
@Table(name = "TLS_STEP_OUTPUT_TYPES")
public class StepOutputType implements Serializable, GenericEntity<StepOutputType> {

	private static final long serialVersionUID = -7891853318409555357L;

	@Transient
	private String busObjectCode = "SOT";

	@Id
	@Column(name = "SOT_RID_STEP_OUTPUT_TYPES", length = 25)
	private String stepOutputTypeRid;

	@Column(name = "SOT_RID_STEP_OUTPUT_CATEGORY", length = 25)
	private String stepOutputCategoryRid;

	@Column(name = "SOT_CDE_OUTPUT_TYPE", length = 10)
	private String outputTypeCode;

	@Column(name = "SOT_NME_OUTPUT_TYPE", length = 256)
	private String outputTypeName;

	@Column(name = "SOT_DSC_OUTPUT_TYPE", length = 1024)
	private String outputTypeDescription;

	@Column(name = "SOT_IND_LENDER", length = 1)
	private String lenderIndicator;

	@Column(name = "SOT_IND_BORROWER", length = 1)
	private String borrowerIndicator;

	@Column(name = "SOT_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SOT_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SOT_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SOT_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SOT_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SOT_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "SOT_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SOT_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SOT_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SOT_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(StepOutputType source) {
		this.stepOutputCategoryRid = source.getStepOutputCategoryRid();
		this.outputTypeCode = source.getOutputTypeCode();
		this.outputTypeName = source.getOutputTypeName();
		this.outputTypeDescription = source.getOutputTypeDescription();
		this.lenderIndicator = source.getLenderIndicator();
		this.borrowerIndicator = source.getBorrowerIndicator();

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
		return this.getStepOutputTypeRid();
	}

	@Override
	public StepOutputType createNewInstance() {
		StepOutputType newInstance = new StepOutputType();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setStepOutputTypeRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
