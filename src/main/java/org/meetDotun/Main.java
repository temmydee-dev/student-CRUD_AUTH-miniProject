package org.meetDotun;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

import static org.meetDotun.DbConnectionTest.getConnection;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static void main() throws InterruptedException {
        UserRepository repoObject = new UserRepository();
        UserUpdateDeleteDemo upDelObject = new UserUpdateDeleteDemo();
        PasswordHasher authObject = new PasswordHasher();
        AuthService inOutObject = new AuthService();
        PasswordResetService passwordResetObject = new PasswordResetService();

        Scanner userInput = new Scanner(System.in);


        try (Connection connect = getConnection()) {
            // testing that database is listening to this program
//            System.out.println("Connected to SQL Server: " + connect.getMetaData().getDatabaseProductName());
//            System.out.println("Driver: " + connect.getMetaData().getDriverName());

//            System.out.println("Connecting..");
//            Thread.sleep(2000);

            // formatted message to handling creating of new users
//            for (int i = 1; i < 3; i++){
//                System.out.print("Enter a valid full name: ");
//                String userFullName = userInput.nextLine();
//
//                System.out.print("Enter a valid email: ");
//                String userEmail = userInput.nextLine();
//
//                System.out.print("Enter a valid password: ");
//                String userPassword = userInput.nextLine();
//                int inserted =
//                        repoObject.createUser(userFullName, userEmail, userPassword);
//                System.out.println("Inserted row count: " + inserted);
//                System.out.println();
//            }

            // handling the updating and deleting of students
//            System.out.println("Before updates: ");
//            repoObject.printAllUsers();
//            int updated =
//            upDelObject.updateUserProfile( 1, "Ridwan Fresh", "ridwanfresh@gmail.com" );
//            System.out.println("Rows affected: " + updated);
//            System.out.println("------------");
//            System.out.println("Loading...");
//            Thread.sleep(2000);
//            System.out.println("Before Deleting: ");
//            repoObject.printAllUsers();
//            int deleted =
//            upDelObject.deleteUserEmail( "adelolu@gmail.com" );
//            System.out.println("Rows affected: " + deleted);
//            repoObject.printAllUsers();

            // handling our newly created register method
//            boolean insertRegister =
//            authObject.register("eniola wole", "eniolawole@gmail.com", "test@123");
//
//            System.out.println(insertRegister);

            //search for user per email
//            System.out.print("Enter a valid email: ");
//            String userValue = userInput.nextLine();
//            repoObject.findUserByEmail(userValue);
//
//            System.out.print("Enter a valid email: ");
//            String userValue2 = userInput.nextLine();
//            repoObject.findUserByEmail(userValue2);

//            System.out.println("Hii there! Kindly Login to proceed:");
//            System.out.print("Enter email: ");
//            String userEmail = userInput.nextLine();
//            System.out.print("Enter password: ");
//            String userPassword = userInput.nextLine();
//
//            inOutObject.login(userEmail, userPassword);
//
//            System.out.println("Would you like to logout?(yes or no) ");
//            String validationInput = userInput.nextLine().toLowerCase();
//            if (validationInput.equals("yes")){
//                inOutObject.logout();
//            }
//            else if (validationInput.equals("no")){
//                System.out.println("Would you like to change your password? (yes or no)");
//                String userInput2 = userInput.nextLine().toLowerCase();
//                if (userInput2.equals("yes")){
//                    System.out.println("Your email is: " + userEmail);
//                    passwordResetObject.requestPasswordReset(userEmail);
//                }
//                else{
//                    System.out.println("You are being logout...\nLoading");
//                    Thread.sleep(2000);
//                    inOutObject.logout();
//                }
//            }
//            else{
//                System.out.println("Invalid option, kindly try again!");
//            }


            System.out.println("\t\t\t\t\t\t\t\t\t\tFORGOT PASSWORD FLOW\t\t\t\t\t\t\t\t\t\t");
            System.out.println("Enter the following to reset your password: ");
            System.out.print("Enter email: ");
            String userInput3 = userInput.nextLine();

            System.out.print("Enter token: ");
            String userInput4 = userInput.nextLine();

            System.out.print("Enter your new password: ");
            String userInput5 = userInput.nextLine();

            passwordResetObject.resetPassword(userInput3, userInput4, userInput5);

            System.out.println("Hii " + userInput3 + "! Kindly Login to proceed:");
            System.out.print("Enter email: ");
            String userEmail = userInput.nextLine();
            System.out.print("Enter password: ");
            String userPassword = userInput.nextLine();

            inOutObject.login(userEmail, userPassword);

            System.out.println("Would you like to logout?(yes or no) ");
            String validationInput = userInput.nextLine().toLowerCase();
            if (validationInput.equals("yes")){
                inOutObject.logout();
            }
            else{
                System.out.println("Invalid option, kindly try again!");
                System.out.println("You are being logout...\nLoading");
                Thread.sleep(2000);
                inOutObject.logout();
            }

//            String userInput5 = userInput.nextLine();
//            System.out.println("-------------");
        } catch (SQLException e) {
            System.out.println("SQL ErrorCode: " + e.getErrorCode() + "\nSQL state: " + e.getSQLState());
        }
    }
}