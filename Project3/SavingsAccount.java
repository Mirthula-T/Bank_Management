public class SavingsAccount extends Account {
    private static final double MIN_BALANCE = 500.0;

    public SavingsAccount(String accountHolder, String accountNumber, double balance) {
        super(accountHolder, accountNumber, balance, "SAVINGS");
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        System.out.println(" Deposited Rs" + amount + ", New Balance: Rs" + balance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (balance - amount >= MIN_BALANCE) {
            balance -= amount;
            System.out.println("Withdrawn Rs" + amount + ", New Balance: Rs" + balance);
            return true;
        } else {
            System.out.println(" Minimum balance Rs" + MIN_BALANCE + " must be maintained!");
            return false;
        }
    }
}
