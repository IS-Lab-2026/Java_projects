package ikibina;

import com.mycompany.ikibinamanager.IkibinaDAO;
import java.sql.SQLException;
import java.util.List;

public class IkibinaManager {
    private final IkibinaDAO dao;

    public IkibinaManager(IkibinaDAO dao) {
        this.dao = dao;
    }

    public Object[] getGroupConfig() throws SQLException { return dao.getGroupConfig(); }
    public void saveGroupConfig(String name, double contribution, int activeRound) throws SQLException {
        dao.saveGroupConfig(name, contribution, activeRound);
    }

    public List<Member> getMembers() throws SQLException { return dao.findAllMembers(); }
    public void addMember(String code, int turn, String name, String phone) throws SQLException {
        if (code == null || code.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Code and Name are required.");
        }
        dao.insertMember(new Member(code.trim(), turn, name.trim(), phone == null ? "" : phone.trim()));
    }
    public void removeMember(String code) throws SQLException { dao.deleteMemberByCode(code); }

    public List<Object[]> getPaidMembers(int roundNo) throws SQLException { return dao.findPaidMembersByRound(roundNo); }
    public double getRoundTotal(int roundNo) throws SQLException { return dao.getRoundTotal(roundNo); }
    public void markPaid(String code, int roundNo, double amount) throws SQLException { dao.recordPayment(code, roundNo, amount); }
    public void deletePayment(String code, int roundNo) throws SQLException { dao.deletePayment(code, roundNo); }

    public void recordPayout(String code, int roundNo, double amount) throws SQLException { dao.recordPayout(code, roundNo, amount); }
    public int getCyclePayoutCount() throws SQLException { return dao.countCyclePayouts(); }
    public List<String> getPayoutHistory() throws SQLException { return dao.findPayoutHistory(); }
    public void resetCycle() throws SQLException { dao.resetCycle(); }
}
