import java.util.*;

// Created  Custom Exceptions for name, amount, balance,
class InvalidNameException extends Exception {
    public InvalidNameException(String msg) {
        super(msg);
    }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String msg) {
        super(msg);
    }
}

class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String msg) {
        super(msg);
    }
}

class AccountNotFoundException extends Exception {
    public AccountNotFoundException(String msg) {
        super(msg);
    }
}

//Using abstraction 
interface AccountOpperation{
    void deposit(double amount) throws InvalidAmountException;
    void withdraw(double amount) throws InvalidAmountException,InsufficientBalanceException;
    void showBalance();
}

// Account class for Account_number, Name, Balance 
class Account implements AccountOpperation {
   private String Account_number;
   private String Name;
   private double Balance;

   //getters setters 

   public String getAccount_number() {
		return Account_number;
	}
	public void setAccount_number(String account_number) {
		Account_number = account_number;
	}
	public String getName() {
		return Name;
	}
	public void setName(String name) {
		Name = name;
	}
	public double getBalance() {
		return Balance;
	}
	public void setBalance(double balance) {
		Balance = balance;
	}

     
   

    public Account(String Account_number, String Name) {
        this.Account_number = Account_number;
        this.Name = Name;
        this.Balance = 0.0;
    }

    public  void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0)
            throw new InvalidAmountException("Deposit amount must be greater than 0.");
        Balance += amount;
    }

    public  void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0)
            throw new InvalidAmountException("Withdrawal amount must be greater than 0.");
        if (amount > Balance)
            throw new InsufficientBalanceException("Insufficient AMount.");
        Balance -= amount;
    }

    public void showBalance() {
        System.out.println("Account No: " + Account_number + " | Name: " + Name + " | Balance: " + Balance);
    }
}

//  Bank operations Using HashMap
class Bank {
    static HashMap<String, Account> accounts = new HashMap<>();
    static Scanner sc = new Scanner(System.in);
    static Random rand = new Random();

    // to Create Account
    public static void createAccount() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            if (name.isEmpty())
                throw new InvalidNameException("Name should not  be empty.");

            // To Generate unique account number
            String initials = getInitials(name);  //taking initial words from name : Karanam Harish KH
            String Account_number;
            do {
                Account_number = initials + (1000 + rand.nextInt(9000)); //rand generates numbers from 1 to 8999 //so KH1234
            } while (accounts.containsKey(Account_number));

            Account a = new Account(Account_number, name);
            accounts.put(Account_number, a);
            System.out.println("Account created successfully! Account Number: " + Account_number); //KH1234
        } catch (InvalidNameException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Deposit
    public static void deposit() {
        try {
            System.out.print("Enter Account Number: ");
            String Account_number = sc.nextLine();
            Account a = getAccount(Account_number);

            System.out.print("Enter Amount to Deposit: ");
            double amt = Double.parseDouble(sc.nextLine());
            a.deposit(amt);
            System.out.println("Amount Deposited Successfully!");
            a.showBalance();
        } catch (AccountNotFoundException | InvalidAmountException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid input. Enter numeric amount.");
        }
    }

    // Withdraw
    public static void withdraw() {
        try {
            System.out.print("Enter Account Number: ");
            String Account_number = sc.nextLine();
            Account a = getAccount(Account_number);

            System.out.print("Enter Amount to Withdraw: ");
            double amt = Double.parseDouble(sc.nextLine());
            a.withdraw(amt);
            System.out.println("Amount Withdrawn Successfully!");
            a.showBalance();
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid input. Enter numeric amount.");
        }
    }

    // Transfer
    public static void transfer() {
        try { 
            System.out.print("Enter Your Account Number: ");
            String srcNo = sc.nextLine();
            Account src = getAccount(srcNo);

            System.out.print("Enter Reciiever Account Number: ");
            String destNo = sc.nextLine();
            Account dest = getAccount(destNo);

            if (srcNo.equals(destNo))
                throw new InvalidAmountException("Cannot transfer to the same account.");

            System.out.print("Enter Amount to Transfer: ");
            double amt = Double.parseDouble(sc.nextLine());

            synchronized (Bank.class) { // for thread safety
                src.withdraw(amt);
                dest.deposit(amt);
            }

            System.out.println("Transfer Successful!");
            src.showBalance();
           // dest.showBalance();
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid input. Enter numeric amount.");
        }
    }

    // Show Balance
    public static void showBalance() {
        try {
            System.out.print("Enter Account Number: ");
            String Account_number = sc.nextLine();
            Account a = getAccount(Account_number);
            a.showBalance();
        } catch (AccountNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // if account is not there 
    private static Account getAccount(String Account_number) throws AccountNotFoundException {
        Account a = accounts.get(Account_number);
        if (a == null)
            throw new AccountNotFoundException("Account not found.");
        return a;
    }

    // Helper to generate initials
    private static String getInitials(String name) {
        String[] parts = name.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) sb.append(Character.toUpperCase(p.charAt(0)));
        }
        return sb.toString();
    }
}

// Main Class
public class Banking_System_Simulator {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int ch = 0;
        do {
            System.out.println("\n===== BANKING SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Show Balance");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            try {
                ch = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid number.");
                continue;
            }

            if(ch==1){
                Bank.createAccount();
               
            }
            else if(ch==2){
                Bank.deposit();
                
            }
            else if(ch==3){
                Bank.withdraw();
                
            }
            else if(ch==4){
                Bank.transfer();
                
            }
            else if(ch==5){
                Bank.showBalance();
                
            }
            else if(ch==6){
                System.out.println("Thank u for using Virtusa Banking System");
                
            }

            else{
                System.out.println("Enter valid option ");
            }
            

          
        } while (ch != 6);
        sc.close();
    }
}
