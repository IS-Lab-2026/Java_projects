
package com.gym.management.controller;

import com.gym.management.model.memebership;
import java.util.ArrayList;

public class memebershipController {

    private ArrayList<memebership> memberships;

    public memebershipController() {

        memberships = new ArrayList<>();

        memberships.add(new memebership(1, "Daily", 1, 2000));
        memberships.add(new memebership(2, "Weekly", 7, 10000));
        memberships.add(new memebership(3, "Monthly", 30, 25000));
        memberships.add(new memebership(4, "Quarterly", 90, 65000));
        memberships.add(new memebership(5, "Yearly", 365, 200000));
    }

    public ArrayList<memebership> getAllMemberships() {
        return memberships;
    }

    public memebership searchMembership(int id) {

        for (memebership membership : memberships) {
            if (membership.getMembershipId() == id) {
                return membership;
            }
        }

        return null;
    }

    public boolean addMembership(memebership membership) {

        if (searchMembership(membership.getMembershipId()) != null) {
            return false;
        }

        memberships.add(membership);
        return true;
    }

    public boolean deleteMembership(int id) {

        memebership membership = searchMembership(id);

        if (membership == null) {
            return false;
        }

        memberships.remove(membership);
        return true;
    }
}
