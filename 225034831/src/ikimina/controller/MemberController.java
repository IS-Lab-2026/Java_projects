package ikimina.controller;

import ikimina.model.Ledger;
import ikimina.model.Member;
import ikimina.model.Role;

import java.util.List;

/** Member screens: list, add, activate or deactivate. */
public class MemberController {
    private final Ledger ledger;
    private final AuthController auth;

    MemberController(Ledger ledger, AuthController auth) { this.ledger = ledger; this.auth = auth; }

    public List<Member> all() { return ledger.members(); }

    public List<Member> active() { return ledger.activeMembers(); }

    public String nameOf(int memberId) { return ledger.memberName(memberId); }

    public Member add(String name, String phone, Role role, String username, String password) {
        auth.requireAdmin();
        return ledger.addMember(name, phone, role == null ? Role.MEMBER : role, username, password);
    }

    public void toggleActive(int memberId) {
        auth.requireAdmin();
        Member m = ledger.member(memberId);
        if (m == null) throw new IllegalArgumentException("Member not found");
        if (auth.current() != null && auth.current().id == memberId) {
            throw new IllegalArgumentException("You cannot deactivate yourself");
        }
        ledger.setActive(memberId, !m.active);
    }
}
