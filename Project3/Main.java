//  import java.util.Scanner;

// public class Main {
//     public static void main(String[] args) {
//         Bank bank = new Bank();
//         Scanner sc = new Scanner(System.in);
//         int choice;

//         do {
//             System.out.println("\n=== BANKING APPLICATION ===");
//             System.out.println("1. Create Account");
//             System.out.println("2. Deposit");
//             System.out.println("3. Withdraw");
//             System.out.println("4. View Account");
//             System.out.println("5. Exit");
//             System.out.print("Enter your choice: ");
//             choice = sc.nextInt();
//             sc.nextLine();

//             switch (choice) {
//                 case 1: bank.createAccount(); break;
//                 case 2: bank.deposit(); break;
//                 case 3: bank.withdraw(); break;
//                 case 4: bank.viewAccount(); break;
//                 case 5: System.out.println("Thank you for using our service!"); break;
//                 default: System.out.println("Invalid choice! Try again.");
//             }
//         } while (choice != 5);
//         sc.close();
//     }
// }

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== BANKING APPLICATION ===");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. View Account");
            System.out.println("5. Transfer");
            System.out.println("6. View Transactions");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1: 
                    bank.createAccount(); 
                    break;
                case 2: 
                    bank.deposit(); 
                    break;
                case 3: 
                    bank.withdraw(); 
                    break;
                case 4: 
                    bank.viewAccount(); 
                    break;
                case 5: 
                    bank.transfer();  // new transfer feature
                    break;
                case 6: 
                    bank.viewTransactions();  // new transaction history feature
                    break;
                case 7: 
                    System.out.println("Thank you for using our service!"); 
                    break;
                default: 
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 7);

        sc.close();
    }
}
