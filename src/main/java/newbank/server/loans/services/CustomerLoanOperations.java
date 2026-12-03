package newbank.server.loans.services;

import java.math.BigDecimal;

import newbank.server.loans.models.Customer;
import newbank.server.loans.models.LoanRequest;

public interface CustomerLoanOperations {
	Customer getCustomer(newbank.server.Customer customer);
	LoanRequest newLoanRequest(Customer customer, BigDecimal amount, BigDecimal interestRate);
	Boolean studyCredit(Long loanRequestId);
}
