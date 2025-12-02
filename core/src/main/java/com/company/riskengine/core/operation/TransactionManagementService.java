package com.company.riskengine.core.operation;

import com.company.riskengine.core.dto.TransactionRequestInput;
import com.company.riskengine.core.dto.TransactionRequestOutput;

public interface TransactionManagementService {
  TransactionRequestOutput validateTransaction(TransactionRequestInput transactionRequestInput);
}
