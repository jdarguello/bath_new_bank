package newbank.server.loans.client;
import newbank.server.CustomerID;
import newbank.server.loans.services.LoanService;
import newbank.server.loans.models.Customer;
import java.util.List;

public class LoanClientOperations {
    
    private LoanService loanService;

    public LoanClientOperations() {
        this.loanService = new LoanService();
    }

    public LoanClientOperations(List<Customer> customers) {
        this.loanService = new LoanService(customers);
    }

    public LoanClientOperations(LoanService loanService) {
        this.loanService = loanService;
    }

    /**
     * Processes the terminal input for loan operations of a given customer
     * @param customerID
     * @param command
     * 
     * Use cases:
     * - Know whether a loan is still active
     *      LOANOPERATIONS isActive <loanRequesId> 
     * - Request a new loan
     *      LOANOPERATIONS request <amount> <interestRate> 
     * - Make study credit
     *      LOANOPERATIONS studyCredit <loanRequesId> 
     */
    public String process(CustomerID customerID, String[] command) {
        //Select the operation
        if (command.length < 3) {
            return "Invalid command. Please provide the correct number of arguments.";
        }
        String operation = command[1];
        switch (operation) {
            case "isActive":
                Boolean isActive = null;
                try {
                    isActive = this.isActive(command[2]);
                } catch (Exception e) {
                    return "Error checking loan status: " + e.getMessage();
                }
                return "Loan is " + (isActive ? "active" : "inactive");
            case "request":
                // Handle request operation
                break;
            case "studyCredit":
                // Handle studyCredit operation
                break;
            default:
                return "Unknown command: " + operation;
        }
        return "Operation processed successfully.";
    }

    private boolean isActive(String loanRequestId) {
        return loanService.activeLoan(Long.parseLong(loanRequestId));
    }
}
