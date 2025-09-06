public class CurrentAccount extends Account {
    public CurrentAccount(String accountHolder, String accountNumber, double balance) {
        super(accountHolder, accountNumber, balance, "CURRENT");
    }

    @Override
    public void deposit(double amount) {
        balance += amount;
        System.out.println(" Deposited Rs" + amount + ". New Balance: Rs" + balance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            System.out.println("Withdrawn Rs" + amount + ". New Balance: Rs" + balance);
            return true;
        } else {
            System.out.println(" Insufficient funds!");
            return false;
        }
    }
}
