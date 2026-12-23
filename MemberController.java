
package com.gym.management.controller;

import com.gym.management.model.Member;
import java.util.ArrayList;

public class MemberController {

    private ArrayList<Member> members;

    // Constructor
    public MemberController(ArrayList<Member> members) {
        this.members = members;
    }

    // Register member
    public boolean registerMember(Member member) {
        if (searchMember(member.getMemberId()) != null) {
            return false;
        }

        members.add(member);
        return true;
    }

    // Search member
    public Member searchMember(int memberId) {
        for (Member member : members) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }

        return null;
    }

    // Update member
    public boolean updateMember(int memberId,
                                String fullName,
                                String phoneNumber,
                                String email,
                                String membershipType) {

        Member member = searchMember(memberId);

        if (member == null) {
            return false;
        }

        member.setFullName(fullName);
        member.setPhoneNumber(phoneNumber);
        member.setEmail(email);
        member.setMembershipType(membershipType);

        return true;
    }

    // Delete member
    public boolean deleteMember(int memberId) {
        Member member = searchMember(memberId);

        if (member == null) {
            return false;
        }

        members.remove(member);
        return true;
    }

    // View all members
    public ArrayList<Member> getAllMembers() {
        return members;
    }
}
