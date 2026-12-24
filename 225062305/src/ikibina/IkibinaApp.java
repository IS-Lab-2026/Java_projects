package ikibina;

import com.mycompany.ikibinamanager.IkibinaDAO;
import com.mycompany.ikibinamanager.IkibinaFrame;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class IkibinaApp {
    private static boolean initialized = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->{
            IkibinaFrame frame = new IkibinaFrame();
            IkibinaManager manager = new IkibinaManager(new IkibinaDAO());

            reloadAll(manager, frame, true);

            frame.getBtnSaveGroup().addActionListener(e -> {
                try {
                    double contrib = Double.parseDouble(frame.getContributionInput());
                    manager.saveGroupConfig(frame.getGroupNameInput(), contrib, frame.getActiveRoundValue());
                    reloadAll(manager, frame, false);
                    frame.showInfo("Group saved.");
                } catch (NumberFormatException ex) {
                    frame.showError("Contribution must be a number.");
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnPrevRound().addActionListener(e -> {
                try {
                    Object[] cfg = manager.getGroupConfig();
                    int current = (Integer) cfg[2];
                    int prev = Math.max(1, current - 1);
                    manager.saveGroupConfig((String) cfg[0], (Double) cfg[1], prev);
                    frame.setSelectedViewRound(prev);
                    reloadAll(manager, frame, false);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnNextRound().addActionListener(e -> {
                try {
                    Object[] cfg = manager.getGroupConfig();
                    int next = ((Integer) cfg[2]) + 1;
                    manager.saveGroupConfig((String) cfg[0], (Double) cfg[1], next);
                    frame.setSelectedViewRound(next);
                    reloadAll(manager, frame, false);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getCmbViewRound().addActionListener(e -> {
                if (initialized) {
                    reloadAll(manager, frame, false);
                }
            });

            frame.getBtnAddMember().addActionListener(e -> {
                String code = JOptionPane.showInputDialog(frame, "Member Code:");
                if (code == null || code.isBlank()) return;
                String turnStr = JOptionPane.showInputDialog(frame, "Turn Number:");
                if (turnStr == null || turnStr.isBlank()) return;
                String name = JOptionPane.showInputDialog(frame, "Full Name:");
                if (name == null || name.isBlank()) return;
                String phone = JOptionPane.showInputDialog(frame, "Phone:");
                try {
                    manager.addMember(code, Integer.parseInt(turnStr.trim()), name, phone);
                    reloadAll(manager, frame, false);
                } catch (NumberFormatException ex) {
                    frame.showError("Turn must be a number.");
                } catch (IllegalArgumentException | SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnDeleteMember().addActionListener(e -> {
                String code = frame.getSelectedMemberCode();
                if (code == null) {
                    frame.showError("Click a member in table 1 first.");
                    return;
                }
                if (!frame.confirm("Delete member " + code + "?")) return;
                try {
                    manager.removeMember(code);
                    reloadAll(manager, frame, false);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnRecordPayment().addActionListener(e -> {
                String code = frame.getSelectedPaymentMemberCode();
                if (code == null) return;
                try {
                    double contrib = Double.parseDouble(frame.getContributionInput());
                    manager.markPaid(code, frame.getSelectedViewRound(), contrib);
                    reloadAll(manager, frame, false);
                } catch (NumberFormatException | SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnDeletePayment().addActionListener(e -> {
                String code = frame.getSelectedPaymentMemberCode();
                if (code == null) return;
                try {
                    manager.deletePayment(code, frame.getSelectedViewRound());
                    reloadAll(manager, frame, false);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnRecordPayout().addActionListener(e -> {
                String code = frame.getSelectedPayoutRecipientCode();
                if (code == null) return;
                try {
                    int roundNo = frame.getSelectedViewRound();
                    double total = manager.getRoundTotal(roundNo);
                    manager.recordPayout(code, roundNo, total);
                    reloadAll(manager, frame, false);
                    frame.showInfo("Payout recorded for " + code);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnPayoutHistory().addActionListener(e -> {
                try {
                    List<String> history = manager.getPayoutHistory();
                    String msg = history.isEmpty() ? "No payouts yet." : String.join("\n", history);
                    frame.showInfo(msg);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.getBtnResetCycle().addActionListener(e -> {
                if (!frame.confirm("Reset all payments, payouts, and active round?")) return;
                try {
                    manager.resetCycle();
                    frame.setSelectedViewRound(1);
                    reloadAll(manager, frame, false);
                } catch (SQLException ex) {
                    frame.showError(ex.getMessage());
                }
            });

            frame.showHome();
            frame.setVisible(true);
        });
    }

    private static void reloadAll(IkibinaManager manager, IkibinaFrame frame, boolean syncViewRound) {
        try {
            Object[] cfg = manager.getGroupConfig();
            String groupName = (String) cfg[0];
            double contrib = (Double) cfg[1];
            int activeRound = (Integer) cfg[2];

            frame.syncViewRoundOptions(activeRound);
            frame.setGroupInfo(groupName, contrib, activeRound);
            if (syncViewRound) {
                frame.setSelectedViewRound(activeRound);
                initialized = true;
            }

            List<Member> members = manager.getMembers();
            frame.setHomeSummary(groupName, contrib, activeRound, members.size());
            frame.setMembers(members);

            int viewRound = frame.getSelectedViewRound();
            frame.setRoundRows(manager.getPaidMembers(viewRound), viewRound);

            double total = manager.getRoundTotal(viewRound);
            int payoutsDone = manager.getCyclePayoutCount();
            String nextPayout = members.isEmpty() ? "-" : members.get(payoutsDone % members.size()).getName()
                    + " (#" + members.get(payoutsDone % members.size()).getTurn() + ")";

            frame.setSummary(members.size(), viewRound, total, nextPayout, payoutsDone, members.size());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
