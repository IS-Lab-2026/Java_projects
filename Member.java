

package com.gym.management.model;

public class Member {

    private int memberId;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String membershipType;

    // Constructor
    public Member(int memberId, String fullName,
                  String phoneNumber, String email,
                  String membershipType) {

        this.memberId = memberId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.membershipType = membershipType;
    }

    // Getters
    public int getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getMembershipType() {
        return membershipType;
    }

    // Setters
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    // Display member information
    public void displayMember() {

        System.out.println("------------------------------");
        System.out.println("Member ID: " + memberId);
        System.out.println("Full Name: " + fullName);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("Email: " + email);
        System.out.println("Membership Type: " + membershipType);
        System.out.println("------------------------------");
    }
}
