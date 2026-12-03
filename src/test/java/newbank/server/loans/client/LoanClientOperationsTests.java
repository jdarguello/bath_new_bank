package newbank.server.loans.client;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import newbank.server.loans.models.Customer;
import newbank.server.loans.models.LoanRequest;
import newbank.server.loans.services.LoanService;

public class LoanClientOperationsTests {

	private static final String INVALID_ARGS = "Invalid command. Please provide the correct number of arguments.";
	private static final String PROCESSED = "Operation processed successfully.";

	private LoanClientOperations operations;
	private newbank.server.Customer bankAlice;

	@BeforeEach
	public void setUp() {
		Customer alice = new Customer(1L, "Alice Smith", "NI-AS-001", new ArrayList<>(), new ArrayList<>());
		bankAlice = new newbank.server.Customer(1, "Alice Smith", null);

		// Approved and active
		alice.addLoanRequest(new LoanRequest(101L, alice, bd("1000.00"), bd("800.00"), bd("0.05"), true, true, false,
				new ArrayList<>()));
		// New request: pending, not approved, not active
		alice.addLoanRequest(new LoanRequest(102L, alice, bd("500.00"), bd("0.05")));
		// Fully paid: approved but closed
		alice.addLoanRequest(new LoanRequest(103L, alice, bd("2000.00"), bd("0.00"), bd("0.05"), false, true, false,
				new ArrayList<>()));
		// Rejected: not approved, not active, not pending
		alice.addLoanRequest(new LoanRequest(104L, alice, bd("3000.00"), bd("0.00"), bd("0.05"), false, false, false,
				new ArrayList<>()));

		operations = new LoanClientOperations(new ArrayList<>(List.of(alice)));
	}

	// --- Argument validation ---

	@Test
	public void processRejectsCommandWithOnlyKeyword() {
		assertEquals(INVALID_ARGS, operations.process(bankAlice, cmd("LOANOPERATIONS")));
	}

	@Test
	public void processRejectsCommandWithoutArgument() {
		assertEquals(INVALID_ARGS, operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive")));
	}

	@Test
	public void processRejectsEmptyCommand() {
		assertEquals(INVALID_ARGS, operations.process(bankAlice, new String[0]));
	}

	@ParameterizedTest
	@ValueSource(strings = {"delete", "ISACTIVE", "isactive", ""})
	public void processReportsUnknownOperation(String operation) {
		assertEquals("Unknown command: " + operation,
				operations.process(bankAlice, cmd("LOANOPERATIONS", operation, "101")));
	}

	// --- isActive ---

	@Test
	public void isActiveReportsActiveForApprovedOpenLoan() {
		assertEquals("Loan is active", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "101")));
	}

	@Test
	public void isActiveReportsInactiveForPendingLoan() {
		assertEquals("Loan is inactive", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "102")));
	}

	@Test
	public void isActiveReportsInactiveForClosedLoan() {
		assertEquals("Loan is inactive", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "103")));
	}

	@Test
	public void isActiveReportsInactiveForRejectedLoan() {
		assertEquals("Loan is inactive", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "104")));
	}

	@Test
	public void isActiveReportsInactiveForUnknownLoanId() {
		assertEquals("Loan is inactive", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "999")));
	}

	@ParameterizedTest
	@ValueSource(strings = {"abc", "10.5", "", " 101"})
	public void isActiveReturnsErrorForNonNumericLoanId(String loanId) {
		String response = operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", loanId));
		assertTrue(response.startsWith("Error checking loan status: "), response);
	}

	@Test
	public void isActiveIgnoresExtraArguments() {
		assertEquals("Loan is active", operations.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "101", "extra")));
	}

	// --- request / studyCredit (not implemented yet: placeholders) ---

	@Test
	public void requestIsAcceptedButNotYetImplemented() {
		assertEquals(PROCESSED, operations.process(bankAlice, cmd("LOANOPERATIONS", "request", "1000", "5")));
	}

	@Test
	public void studyCreditIsAcceptedButNotYetImplemented() {
		assertEquals(PROCESSED, operations.process(bankAlice, cmd("LOANOPERATIONS", "studyCredit", "102")));
	}

	// --- Constructors ---

	@Test
	public void loanServiceConstructorDelegatesToGivenService() {
		Customer bob = new Customer(2L, "Bob Jones", "NI-BJ-002", new ArrayList<>(), new ArrayList<>());
		bob.addLoanRequest(new LoanRequest(201L, bob, bd("5000.00"), bd("4000.00"), bd("0.04"), true, true, false,
				new ArrayList<>()));
		LoanClientOperations withService = new LoanClientOperations(new LoanService(List.of(bob)));

		assertEquals("Loan is active", withService.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "201")));
		assertEquals("Loan is inactive", withService.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "101")));
	}

	@Test
	public void defaultConstructorUsesMockData() {
		LoanClientOperations withMockData = new LoanClientOperations();

		// Loan 99 is an approved, active loan in LoanMockData; loan 10 is a pending
		// request
		assertEquals("Loan is active", withMockData.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "99")));
		assertEquals("Loan is inactive", withMockData.process(bankAlice, cmd("LOANOPERATIONS", "isActive", "10")));
	}

	// --- Helpers ---

	private static String[] cmd(String... parts) {
		return parts;
	}

	private static BigDecimal bd(String value) {
		return new BigDecimal(value);
	}
}
