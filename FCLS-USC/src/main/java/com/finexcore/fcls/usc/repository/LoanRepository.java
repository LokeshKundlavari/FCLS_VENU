package com.finexcore.fcls.usc.repository;

import com.finexcore.fcls.usc.data.entity.Loans;

public interface LoanRepository extends GenericRepository<Loans> {
	Loans findByLegacyRid(String legacyRid);
}
