package ikimina.controller;

import ikimina.model.Ledger;
import ikimina.model.Member;
import ikimina.model.Role;

/** Handles login, logout and decides who is allowed to do what. */
public class AuthController {
    private final Ledger ledger;
    private Member current;

    AuthController(Ledger ledger) { this.ledger = ledger; }

    /** Returns the logged-in member, or null when the username or password is wrong. */
    public Member login(String username, String password) {
        current = ledger.login(Input.text(username), password == null ? "" : password);
        return current;
    }

    public void logout() { current = null; }

    public Member current() { return current; }

    public boolean loggedIn() { return current != null; }

    public boolean isAdmin() { return current != null && current.role == Role.ADMIN; }

    /** Admin or treasurer. */
    public boolean isStaff() {
        return current != null && (current.role == Role.ADMIN || current.role == Role.TREASURER);
    }

    void requireAdmin() {
        if (!isAdmin()) throw new IllegalStateException("Only the admin can do this");
    }

    void requireStaff() {
        if (!isStaff()) throw new IllegalStateException("Only the admin or treasurer can do this");
    }
}
