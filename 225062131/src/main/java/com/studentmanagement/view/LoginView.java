/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.view;
import java.util.Scanner;
/**
 *
 * @author maria
 */
public class LoginView {
    private Scanner input = new Scanner(System.in);

    public String getUsername() {

        System.out.print("Enter username: ");

        return input.nextLine();
    }

    public String getPassword() {

        System.out.print("Enter password: ");

        return input.nextLine();
    }

    public void showMessage(String message) {
        System.out.println(message);
    } 
}
