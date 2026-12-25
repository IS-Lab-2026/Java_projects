package com.mycompany.scm;

/**
 * Session = remembers WHO is logged in, so every screen can check the role.
 * The variables are static (shared by the whole program), like the
 * "static fields" in your Part 2 notes.
 */
public class Session {

    public static String username = "";
    public static String fullName = "";
    public static String role = "";

    // the five roles of the system (also used by the Users screen)
    public static final String[] ROLES = {
        "Admin", "Warehouse Manager", "Procurement Officer", "Sales Officer", "Logistics Officer"
    };

    public static boolean isRole(String name) {
        return role.equals(name);
    }

    public static void clear() {
        username = "";
        fullName = "";
        role = "";
    }

    // Which role may open which screen? Admin may open everything.
    public static boolean canOpen(String module) {
        if (role.equals("Admin")) {
            return true;
        }
        if (module.equals("reports")) {
            return true;                      // every role can read reports
        }
        if (module.equals("products") || module.equals("inventory")) {
            return role.equals("Warehouse Manager");
        }
        if (module.equals("suppliers")) {
            return role.equals("Procurement Officer");
        }
        if (module.equals("purchase")) {
            return role.equals("Procurement Officer") || role.equals("Warehouse Manager");
        }
        if (module.equals("orders")) {
            return role.equals("Sales Officer") || role.equals("Logistics Officer");
        }
        if (module.equals("shipments")) {
            return role.equals("Logistics Officer");
        }
        return false;                         // "users" screen: Admin only
    }
}
