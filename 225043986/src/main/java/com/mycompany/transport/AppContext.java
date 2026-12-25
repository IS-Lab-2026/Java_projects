package com.mycompany.transport;

import java.awt.Window;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class AppContext {

    private static final AppContext INSTANCE = new AppContext();

    private String currentUsername;
    private String currentRole;

    private JFrame loginFrame;
    private JFrame registerFrame;
    private JFrame dashboardFrame;
    private JFrame bookingFrame;
    private JFrame myBookingsFrame;
    private JFrame paymentFrame;
    private JFrame bookedFrame;

    private AppContext() {
    }

    public static AppContext getInstance() {
        return INSTANCE;
    }

    public void setSession(String username, String role) {
        this.currentUsername = username;
        this.currentRole = role;
    }

    public void clearSession() {
        this.currentUsername = null;
        this.currentRole = null;
        closeWindow(dashboardFrame);
        closeWindow(bookingFrame);
        closeWindow(myBookingsFrame);
        closeWindow(paymentFrame);
        closeWindow(bookedFrame);
        dashboardFrame = null;
        bookingFrame = null;
        myBookingsFrame = null;
        paymentFrame = null;
        bookedFrame = null;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public void openLogin(Window current) {
        closeWindow(current);
        if (loginFrame == null || !loginFrame.isDisplayable()) {
            loginFrame = new template();
        }
        showFrame(loginFrame);
    }

    public void openRegister(Window current) {
        closeWindow(current);
        if (registerFrame == null || !registerFrame.isDisplayable()) {
            registerFrame = new registerform();
        }
        showFrame(registerFrame);
    }

    public void openDashboard(Window current, String username) {
        this.currentUsername = username;
        closeWindow(current);
        if (dashboardFrame == null || !dashboardFrame.isDisplayable()) {
            dashboardFrame = new dashboard();
        }
        showFrame(dashboardFrame);
    }

    public void openBooking(Window current) {
        closeWindow(current);
        if (bookingFrame == null || !bookingFrame.isDisplayable()) {
            bookingFrame = new bookingform();
        }
        showFrame(bookingFrame);
    }

    public void openMyBookings(Window current) {
        closeWindow(current);
        if (myBookingsFrame == null || !myBookingsFrame.isDisplayable()) {
            myBookingsFrame = new mybookings();
        }
        showFrame(myBookingsFrame);
    }

    public void openPayment(Window current) {
        closeWindow(current);
        if (paymentFrame == null || !paymentFrame.isDisplayable()) {
            paymentFrame = new paymentform();
        }
        showFrame(paymentFrame);
    }

    public void openBookedForm(Window current) {
        if (!LoginHandler.canAccessBookedForm()) {
            JOptionPane.showMessageDialog(
                    current,
                    "Access denied: Booked Passengers is only available to Admin users.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        closeWindow(current);
        if (bookedFrame == null || !bookedFrame.isDisplayable()) {
            bookedFrame = new bookedform();
        }
        showFrame(bookedFrame);
    }

    private void showFrame(JFrame frame) {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.toFront();
    }

    private void closeWindow(Window window) {
        if (window != null) {
            window.dispose();
        }
    }
}