import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BankingSystem {

    // =============== ACCOUNT CLASS ===============
    static class Account {
        private String accountNumber;
        private String accountHolderName;
        private String pin;
        private double balance;
        private List<String> transactions;

        public Account(String accountNumber, String accountHolderName, String pin, double initialDeposit) {
            this.accountNumber = accountNumber;
            this.accountHolderName = accountHolderName;
            this.pin = pin;
            this.balance = initialDeposit;
            this.transactions = new ArrayList<>();
            addTransaction("Account Created | Initial Deposit: ₹" + initialDeposit);
        }

        public String getAccountNumber() { return accountNumber; }
        public String getAccountHolderName() { return accountHolderName; }
        public String getPin() { return pin; }
        public double getBalance() { return balance; }

        public void setPin(String newPin) {
            this.pin = newPin;
        }

        public void deposit(double amount) {
            if (amount > 0) {
                balance += amount;
                addTransaction("Deposit: +₹" + amount + " | Balance: ₹" + balance);
            }
        }

        public boolean withdraw(double amount) {
            if (amount > 0 && amount <= balance) {
                balance -= amount;
                addTransaction("Withdrawal: -₹" + amount + " | Balance: ₹" + balance);
                return true;
            }
            return false;
        }

        public boolean transfer(Account toAccount, double amount) {
            if (amount > 0 && amount <= balance) {
                balance -= amount;
                toAccount.balance += amount;

                addTransaction("Transfer Out: -₹" + amount + " to " + toAccount.accountNumber + " | Balance: ₹" + balance);
                toAccount.addTransaction("Transfer In: +₹" + amount + " from " + this.accountNumber + " | Balance: ₹" + toAccount.balance);
                return true;
            }
            return false;
        }

        private void addTransaction(String details) {
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
            transactions.add("[" + time + "] " + details);
        }

        public void showTransactions() {
            System.out.println("\n========== Transaction History ==========");
            if (transactions.isEmpty()) {
                System.out.println("No transactions yet.");
            } else {
                for (String t : transactions) {
                    System.out.println(t);
                }
            }
            System.out.println("=========================================");
        }
    }

    // =============== BANK CLASS ===============
    static class Bank {
        private Map<String, Account> accounts = new HashMap<>();
        private int nextAccountNumber = 1001;

        public Account createAccount(String name, String pin, double initialDeposit) {
            String accNo = String.valueOf(nextAccountNumber++);
            Account account = new Account(accNo, name, pin, initialDeposit);
            accounts.put(accNo, account);
            return account;
        }

        public Account getAccount(String accountNumber) {
            return accounts.get(accountNumber);
        }

        public boolean accountExists(String accountNumber) {
            return accounts.containsKey(accountNumber);
        }
    }

    // =============== MAIN PROGRAM ===============
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank();
        Account currentAccount = null;

        while (true) {
            if (currentAccount == null) {
                // ================= MAIN MENU =================
                System.out.println("\n======================================");
                System.out.println("       WELCOME TO JAVA BANK");
                System.out.println("======================================");
                System.out.println("1. Create New Account");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");

                int choice;
                try {
                    choice = Integer.parseInt(sc.nextLine());
                } catch (Exception e) {
                    System.out.println("Invalid input! Please enter a number.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        System.out.print("Enter Full Name: ");
                        String name = sc.nextLine().trim();

                        System.out.print("Set 4-digit PIN: ");
                        String pin = sc.nextLine().trim();

                        if (pin.length() != 4 || !pin.matches("\\d+")) {
                            System.out.println("PIN must be exactly 4 digits!");
                            break;
                        }

                        System.out.print("Enter Initial Deposit Amount: ₹");
                        double deposit;
                        try {
                            deposit = Double.parseDouble(sc.nextLine());
                            if (deposit < 0) {
                                System.out.println("Initial deposit cannot be negative!");
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid amount!");
                            break;
                        }

                        Account newAcc = bank.createAccount(name, pin, deposit);
                        System.out.println("\n✅ Account Created Successfully!");
                        System.out.println("Your Account Number is: " + newAcc.getAccountNumber());
                        System.out.println("Please remember your Account Number and PIN.");
                        break;

                    case 2:
                        System.out.print("Enter Account Number: ");
                        String accNo = sc.nextLine().trim();

                        System.out.print("Enter PIN: ");
                        String enteredPin = sc.nextLine().trim();

                        Account acc = bank.getAccount(accNo);
                        if (acc != null && acc.getPin().equals(enteredPin)) {
                            currentAccount = acc;
                            System.out.println("\n✅ Login Successful! Welcome " + currentAccount.getAccountHolderName());
                        } else {
                            System.out.println("❌ Invalid Account Number or PIN!");
                        }
                        break;

                    case 3:
                        System.out.println("Thank you for using Java Bank. Goodbye!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } else {
                // ================= ACCOUNT MENU =================
                System.out.println("\n======================================");
                System.out.println("  Account: " + currentAccount.getAccountNumber() +
                                   " | " + currentAccount.getAccountHolderName());
                System.out.println("======================================");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transfer Money");
                System.out.println("5. Transaction History");
                System.out.println("6. Change PIN");
                System.out.println("7. Logout");
                System.out.print("Enter your choice: ");

                int choice;
                try {
                    choice = Integer.parseInt(sc.nextLine());
                } catch (Exception e) {
                    System.out.println("Invalid input!");
                    continue;
                }

                switch (choice) {
                    case 1:
                        System.out.printf("\nCurrent Balance: ₹%.2f%n", currentAccount.getBalance());
                        break;

                    case 2:
                        System.out.print("Enter amount to deposit: ₹");
                        try {
                            double amount = Double.parseDouble(sc.nextLine());
                            if (amount <= 0) {
                                System.out.println("Amount must be greater than 0!");
                            } else {
                                currentAccount.deposit(amount);
                                System.out.println("✅ Deposit Successful!");
                                System.out.printf("New Balance: ₹%.2f%n", currentAccount.getBalance());
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid amount!");
                        }
                        break;

                    case 3:
                        System.out.print("Enter amount to withdraw: ₹");
                        try {
                            double amount = Double.parseDouble(sc.nextLine());
                            if (currentAccount.withdraw(amount)) {
                                System.out.println("✅ Withdrawal Successful!");
                                System.out.printf("New Balance: ₹%.2f%n", currentAccount.getBalance());
                            } else {
                                System.out.println("❌ Insufficient Balance or Invalid Amount!");
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid amount!");
                        }
                        break;

                    case 4:
                        System.out.print("Enter Receiver's Account Number: ");
                        String toAccNo = sc.nextLine().trim();

                        if (!bank.accountExists(toAccNo)) {
                            System.out.println("❌ Receiver account does not exist!");
                            break;
                        }
                        if (toAccNo.equals(currentAccount.getAccountNumber())) {
                            System.out.println("❌ Cannot transfer to your own account!");
                            break;
                        }

                        System.out.print("Enter amount to transfer: ₹");
                        try {
                            double amount = Double.parseDouble(sc.nextLine());
                            Account receiver = bank.getAccount(toAccNo);
                            if (currentAccount.transfer(receiver, amount)) {
                                System.out.println("✅ Transfer Successful!");
                                System.out.printf("Your New Balance: ₹%.2f%n", currentAccount.getBalance());
                            } else {
                                System.out.println("❌ Transfer Failed! Insufficient Balance or Invalid Amount.");
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid amount!");
                        }
                        break;

                    case 5:
                        currentAccount.showTransactions();
                        break;

                    case 6:
                        System.out.print("Enter current PIN: ");
                        String oldPin = sc.nextLine().trim();
                        if (!oldPin.equals(currentAccount.getPin())) {
                            System.out.println("❌ Incorrect current PIN!");
                            break;
                        }
                        System.out.print("Enter new 4-digit PIN: ");
                        String newPin = sc.nextLine().trim();
                        if (newPin.length() != 4 || !newPin.matches("\\d+")) {
                            System.out.println("PIN must be exactly 4 digits!");
                        } else {
                            currentAccount.setPin(newPin);
                            System.out.println("✅ PIN changed successfully!");
                        }
                        break;

                    case 7:
                        System.out.println("Logged out successfully.");
                        currentAccount = null;
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }
            }
        }
    }
}