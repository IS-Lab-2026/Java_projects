package ikimina.model;

import java.io.Serializable;

/** A savings group member who can also be a system user. */
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public String name;
    public String phone;
    public Role role;
    public String username;
    public String passHash;
    public boolean active = true;

    @Override public String toString() { return id + " - " + name; }
}
