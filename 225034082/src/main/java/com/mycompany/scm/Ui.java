package com.mycompany.scm;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/**
 * Ui = small helper methods that build Swing components for us,
 * and the place where the COLOURS and FONTS of the whole program are chosen.
 * Change a colour here and every screen changes.
 *
 * Every build method does the same 3 steps you learned in the Swing notes:
 *    1. create the component
 *    2. setBounds(x, y, width, height)   (absolute position, setLayout(null))
 *    3. add it to the frame
 */
public class Ui {

    // ---- palette 1: BLUE, used only on the Login screen (before anyone is logged in) ----
    public static final Color BLUE = new Color(43, 87, 154);       // buttons
    public static final Color DARK_BLUE = new Color(28, 55, 100);  // header band
    public static final Color BACKGROUND = new Color(238, 243, 250);

    // ---- palette 2: GREEN + BEIGE, used on every screen AFTER logging in ----
    public static final Color APP_GREEN = new Color(62, 122, 82);        // buttons
    public static final Color APP_DARK_GREEN = new Color(38, 84, 56);    // header bands, label text
    public static final Color APP_BEIGE = new Color(245, 238, 220);      // window background

    // ---- colours shared by both palettes ----
    public static final Color RED = new Color(192, 57, 43);        // Delete, Exit, Logout
    public static final Color GREEN = new Color(39, 134, 82);      // "Stock OK" message text
    public static final Color GREY = new Color(170, 175, 185);     // disabled buttons

    // the same green and beige as HTML codes, for the tables drawn in DB.showTable
    public static final String TABLE_HEADER = "#265438";           // = APP_DARK_GREEN
    public static final String TABLE_ROW_1 = "#FBF7EA";            // light beige
    public static final String TABLE_ROW_2 = "#EFE4C8";            // darker beige

    // shown in the title bar so you can see WHICH build is running
    public static final String VERSION = "v1.4";

    // ---- the fonts ----
    public static final Font NORMAL = new Font("Arial", Font.PLAIN, 13);
    public static final Font BOLD = new Font("Arial", Font.BOLD, 13);

    // true once somebody has logged in (Session.username is empty before that)
    public static boolean loggedIn() {
        return !Session.username.isEmpty();
    }

    // These three methods give the right colour for "now":
    // blue on the Login screen, green and beige after logging in.
    public static Color mainColor() {
        if (loggedIn()) {
            return APP_GREEN;
        }
        return BLUE;
    }

    public static Color darkColor() {
        if (loggedIn()) {
            return APP_DARK_GREEN;
        }
        return DARK_BLUE;
    }

    public static Color backgroundColor() {
        if (loggedIn()) {
            return APP_BEIGE;
        }
        return BACKGROUND;
    }

    // Call this first in every screen: paints the window background.
    public static void theme(JFrame frame) {
        frame.getContentPane().setBackground(backgroundColor());
    }

    public static JLabel label(JFrame frame, String text, int x, int y, int width) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL);
        label.setForeground(darkColor());
        label.setBounds(x, y, width, 25);
        frame.add(label);
        return label;
    }

    // A coloured band across the top of a window, with white title text.
    public static JLabel header(JFrame frame, String text, int width, int height) {
        JLabel band = new JLabel("  " + text);
        band.setOpaque(true);                       // needed, or the background colour is not painted
        band.setBackground(darkColor());
        band.setForeground(Color.WHITE);
        band.setFont(new Font("Arial", Font.BOLD, 20));
        band.setBounds(0, 0, width, height);
        frame.add(band);
        return band;
    }

    public static JTextField field(JFrame frame, int x, int y, int width) {
        JTextField field = new JTextField();
        field.setFont(NORMAL);
        field.setBounds(x, y, width, 25);
        frame.add(field);
        return field;
    }

    public static JPasswordField passwordField(JFrame frame, int x, int y, int width) {
        JPasswordField field = new JPasswordField();
        field.setFont(NORMAL);
        field.setBounds(x, y, width, 25);
        frame.add(field);
        return field;
    }

    // a label on the left + a text box on the right (one form row)
    public static JTextField row(JFrame frame, String text, int y) {
        label(frame, text, 20, y, 125);
        return field(frame, 150, y, 185);
    }

    public static JButton button(JFrame frame, String text, int x, int y, int width, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(BOLD);
        button.setForeground(Color.WHITE);
        // dangerous actions are red, everything else uses the main colour
        if (text.equals("Delete") || text.equals("Exit") || text.equals("Logout")) {
            button.setBackground(RED);
        } else {
            button.setBackground(mainColor());
        }
        button.setFocusPainted(false);              // no dotted box around the text
        button.setBounds(x, y, width, 32);
        button.addActionListener(listener);
        frame.add(button);
        return button;
    }

    // Use this instead of button.setEnabled(...): a disabled button also turns grey.
    public static void enable(JButton button, boolean on) {
        button.setEnabled(on);
        if (on) {
            button.setBackground(mainColor());
        } else {
            button.setBackground(GREY);
        }
    }

    public static JComboBox<String> combo(JFrame frame, String[] items, int x, int y, int width) {
        JComboBox<String> box = new JComboBox<String>(items);
        box.setFont(NORMAL);
        box.setBounds(x, y, width, 25);
        frame.add(box);
        return box;
    }

    // the big read-only area that shows tables (inside a scroll pane)
    public static JTextPane listPane(JFrame frame, int x, int y, int width, int height) {
        JTextPane pane = new JTextPane();
        pane.setEditable(false);
        JScrollPane scroll = new JScrollPane(pane);
        scroll.setBounds(x, y, width, height);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(mainColor(), 1));
        frame.add(scroll);
        return pane;
    }

    // turns a null from the database into an empty text for a text box
    public static String text(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }
}
