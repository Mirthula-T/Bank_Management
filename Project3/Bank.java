import java.sql.*;
import java.util.Scanner;

public class Bank {
    private Scanner sc = new Scanner(System.in);

    public void createAccount() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter account holder name: ");
            String name = sc.nextLine();
            System.out.print("Enter account number: ");
            String accNumber = sc.nextLine();
            System.out.print("Enter initial deposit: ");
            double balance = sc.nextDouble();
            sc.nextLine();
            System.out.print("Enter account type (SAVINGS/CURRENT): ");
            String type = sc.nextLine().toUpperCase();

            Account account;
            if (type.equals("SAVINGS")) {
                account = new SavingsAccount(name, accNumber, balance);
            } else {
                account = new CurrentAccount(name, accNumber, balance);
            }

            String sql = "INSERT INTO accounts (account_holder, account_number, balance, account_type) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getAccountNumber());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getAccountType());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Account created successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void deposit() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter account number: ");
            String accNumber = sc.nextLine();
            System.out.print("Enter deposit amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();

            String fetchSql = "SELECT * FROM accounts WHERE account_number = ?";
            PreparedStatement fetchPs = conn.prepareStatement(fetchSql);
            fetchPs.setString(1, accNumber);
            ResultSet rs = fetchPs.executeQuery();

            if (rs.next()) {
                Account account = createAccountObjectFromResultSet(rs);
                account.deposit(amount);

                String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
                PreparedStatement updatePs = conn.prepareStatement(updateSql);
                updatePs.setDouble(1, account.getBalance());
                updatePs.setString(2, accNumber);
                updatePs.executeUpdate();
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void withdraw() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter account number: ");
            String accNumber = sc.nextLine();
            System.out.print("Enter withdrawal amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();

            String fetchSql = "SELECT * FROM accounts WHERE account_number = ?";
            PreparedStatement fetchPs = conn.prepareStatement(fetchSql);
            fetchPs.setString(1, accNumber);
            ResultSet rs = fetchPs.executeQuery();

            if (rs.next()) {
                Account account = createAccountObjectFromResultSet(rs);
                if (account.withdraw(amount)) {
                    String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
                    PreparedStatement updatePs = conn.prepareStatement(updateSql);
                    updatePs.setDouble(1, account.getBalance());
                    updatePs.setString(2, accNumber);
                    updatePs.executeUpdate();
                }
            } else {
                System.out.println(" Account not found!");
            }
        } catch (SQLException e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    public void viewAccount() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.print("Enter account number: ");
            String accNumber = sc.nextLine();

            String sql = "SELECT * FROM accounts WHERE account_number = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, accNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Account Holder: " + rs.getString("account_holder"));
                System.out.println("Account Number: " + rs.getString("account_number"));
                System.out.println("Account Type: " + rs.getString("account_type"));
                System.out.println("Balance: Rs" + rs.getDouble("balance"));
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    private Account createAccountObjectFromResultSet(ResultSet rs) throws SQLException {
        String type = rs.getString("account_type");
        if (type.equals("SAVINGS")) {
            return new SavingsAccount(rs.getString("account_holder"), rs.getString("account_number"), rs.getDouble("balance"));
        } else {
            return new CurrentAccount(rs.getString("account_holder"), rs.getString("account_number"), rs.getDouble("balance"));
        }
    }

    //new
    public void transfer() {
    try (Connection conn = DBConnection.getConnection()) {
        System.out.print("Enter sender account number: ");
        String fromAcc = sc.nextLine();
        System.out.print("Enter receiver account number: ");
        String toAcc = sc.nextLine();
        System.out.print("Enter transfer amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        // Fetch sender account
        PreparedStatement ps1 = conn.prepareStatement("SELECT * FROM accounts WHERE account_number=?");
        ps1.setString(1, fromAcc);
        ResultSet rs1 = ps1.executeQuery();

        // Fetch receiver account
        PreparedStatement ps2 = conn.prepareStatement("SELECT * FROM accounts WHERE account_number=?");
        ps2.setString(1, toAcc);
        ResultSet rs2 = ps2.executeQuery();

        if(rs1.next() && rs2.next()) {
            Account sender = createAccountObjectFromResultSet(rs1);
            Account receiver = createAccountObjectFromResultSet(rs2);

            if(sender.withdraw(amount)) {
                receiver.deposit(amount);

                // Update balances
                PreparedStatement updateSender = conn.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?");
                updateSender.setDouble(1, sender.getBalance());
                updateSender.setString(2, fromAcc);
                updateSender.executeUpdate();

                PreparedStatement updateReceiver = conn.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?");
                updateReceiver.setDouble(1, receiver.getBalance());
                updateReceiver.setString(2, toAcc);
                updateReceiver.executeUpdate();

                // Record transactions
                recordTransaction(conn, fromAcc, "TRANSFER_SENT", amount);
                recordTransaction(conn, toAcc, "TRANSFER_RECEIVED", amount);

                System.out.println("Transfer successful!");
            } else {
                System.out.println("Transfer failed due to insufficient funds!");
            }
        } else {
            System.out.println("One or both accounts not found!");
        }

    } catch(SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

private void recordTransaction(Connection conn, String accNumber, String type, double amount) throws SQLException {
    String sql = "INSERT INTO transactions (account_number, type, amount) VALUES (?, ?, ?)";
    PreparedStatement ps = conn.prepareStatement(sql);
    ps.setString(1, accNumber);
    ps.setString(2, type);
    ps.setDouble(3, amount);
    ps.executeUpdate();
}
public void viewTransactions() {
    try (Connection conn = DBConnection.getConnection()) {
        System.out.print("Enter account number: ");
        String accNumber = sc.nextLine();

        String sql = "SELECT * FROM transactions WHERE account_number=? ORDER BY date_time DESC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, accNumber);
        ResultSet rs = ps.executeQuery();

        System.out.println("Transaction History:");
        while(rs.next()) {
            System.out.println(rs.getInt("transaction_id") + " | " +
                               rs.getString("type") + " | " +
                               rs.getDouble("amount") + " | " +
                               rs.getTimestamp("date_time"));
        }
    } catch(SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

}
