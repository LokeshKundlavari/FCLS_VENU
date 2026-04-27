/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * 
 */
//@Entity
@Data
//@Table(schema = "fcls", name = "TLS_PARTY")
public class Party implements Serializable, GenericEntity<Party> {
	/**
	* 
	*/
	private static final long serialVersionUID = 1511763465179153863L;

	@Id
	@Column(name = "PAR_RID_PARTY", length = 20)
	private String partyRid;

	@Column(name = "PAR_XID_PARTY", length = 20)
	private String partyExternalRid;

	@Column(name = "PAR_IID_PARTY", length = 20)
	private String partyInternalRid;

	@Column(name = "PAR_NME_SHORTNAME", length = 100)
	private String partyShortname;

	@Column(name = "PAR_NME_LONGNAME", length = 256)
	private String partyLongname;

	@Column(name = "PAR_CDE_BRANCH", length = 10)
	private String partyBranch;

	@Column(name = "PAR_CDE_DEPARTMENT", length = 10)
	private String partyDepartment;

	@Column(name = "PAR_CDE_SUB_DEPARTMENT", length = 10)
	private String partySubDepartment;

	@Column(name = "PAR_CDE_STATUS", length = 5)
	private String partyStatus;

	@Override
	public void update(Party source) {
		this.partyBranch = source.getPartyBranch();
		this.partyDepartment = source.getPartyDepartment();
		this.partyExternalRid = source.getPartyExternalRid();
		this.partyInternalRid = source.getPartyInternalRid();
		this.partyLongname = source.getPartyLongname();
		this.partyRid = source.getPartyRid();
		this.partyShortname = source.getPartyShortname();
		this.partyStatus = source.getPartyStatus();
		this.partySubDepartment = source.getPartySubDepartment();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return getPartyRid();
	}

	@Override
	public Party createNewInstance() {
		Party newInstance = new Party();
		newInstance.update(this);
		return newInstance;
	}

}
