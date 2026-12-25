package pharmacy;

import javax.swing.*;

/** Remembers who is logged in and what they are allowed to do. */
final class Session {
    enum Role { ADMIN, WORKER }

    private static String username;
    private static Role role;

    private Session() {}

    static void start(String name, Role userRole) {
        username = name;
        role = userRole;
    }

    static void end() {
        username = null;
        role = null;
    }

    static boolean isLoggedIn() { return role != null; }

    static boolean isAdmin() { return role == Role.ADMIN; }

    static String username() { return username; }

    static String roleLabel() { return role == Role.ADMIN ? "Admin" : "Worker"; }

    /**
     * Call first in a screen's constructor. If nobody is logged in (or a worker opens an
     * admin screen) the screen is closed and the Welcome page opens. Returns true if allowed.
     */
    static boolean guard(JFrame frame, boolean adminOnly) {
        if (isLoggedIn() && (!adminOnly || isAdmin())) return true;
        JOptionPane.showMessageDialog(null, adminOnly
                ? "Only an Admin can open this screen. Please log in as Admin."
                : "Please log in first.");
        frame.dispose();
        new Welcome().setVisible(true);
        return false;
    }

    /** Asks "Log out?", then returns to the Welcome page. Works from every screen. */
    static void logoutFrom(JFrame frame, Runnable beforeLeaving) {
        int answer = JOptionPane.showConfirmDialog(frame, "Log out " + username + "?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        if (beforeLeaving != null) beforeLeaving.run();
        end();
        frame.dispose();
        new Welcome().setVisible(true);
    }

    /** Puts "who is logged in" and a Logout button in a bar at the top of the window. */
    static void addLogout(JFrame frame, Runnable beforeLeaving) {
        JLabel who = new JLabel("  Logged in: " + username + " (" + roleLabel() + ")");
        who.setForeground(Theme.TITLE);
        JButton logout = Theme.danger("Logout");
        logout.addActionListener(e -> logoutFrom(frame, beforeLeaving));
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Theme.GREEN_PANEL);
        bar.add(who);
        bar.add(Box.createHorizontalGlue());
        bar.add(logout);
        frame.setJMenuBar(bar);
    }
}
