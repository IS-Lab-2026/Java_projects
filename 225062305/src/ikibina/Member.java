package ikibina;

public class Member {
    private final String code;
    private final int turn;
    private final String name;
    private final String phone;

    public Member(String code, int turn, String name, String phone) {
        this.code = code;
        this.turn = turn;
        this.name = name;
        this.phone = phone;
    }

    public String getCode() { return code; }
    public int getTurn() { return turn; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
}
