package ikimina.model;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The MODEL of the MVC design: all data, all business rules (loan limits, interest, fines, payouts)
 * and file persistence. It knows nothing about screens or user input.
 */
public class Ledger implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final double FINE_PER_LATE_MONTH = 500.0; // currency units, adjustable
    public static final double DEFAULT_RATE = 5.0;          // default loan interest %

    private final List<Member> members = new ArrayList<>();
    private final List<Contribution> contributions = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private final List<Repayment> repayments = new ArrayList<>();
    private final List<Fine> fines = new ArrayList<>();
    private int nextId = 1;

    private transient Path file;
    private transient Store store;

    /** Where the data is written on every change. The desktop app plugs a MySQL database in here. */
    public interface Store { void write(Ledger ledger); }

    public void useStore(Store store) { this.store = store; }

    public int nextId() { return nextId; }

    /** Replaces all data (used when loading from a database). */
    public void restore(List<Member> m, List<Contribution> c, List<Loan> l, List<Repayment> r, List<Fine> f, int nextId) {
        members.clear(); members.addAll(m);
        contributions.clear(); contributions.addAll(c);
        loans.clear(); loans.addAll(l);
        repayments.clear(); repayments.addAll(r);
        fines.clear(); fines.addAll(f);
        this.nextId = nextId;
    }

    /** Makes sure the default administrator exists. */
    public void ensureAdmin() {
        if (members.isEmpty()) addMember("Administrator", "", Role.ADMIN, "admin", "admin123");
    }

    // ---------- persistence ----------

    public static Ledger load(Path file) {
        Ledger s = null;
        if (file.toFile().exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file.toFile()))) {
                s = (Ledger) in.readObject();
            } catch (Exception e) {
                System.err.println("Could not read data file, starting fresh: " + e.getMessage());
            }
        }
        if (s == null) {
            s = new Ledger();
        }
        s.file = file;
        if (s.members.isEmpty()) {
            s.addMember("Administrator", "", Role.ADMIN, "admin", "admin123");
        }
        return s;
    }

    public void save() {
        if (store != null) { store.write(this); return; }
        if (file == null) return;
        try {
            File parent = file.toFile().getParentFile();
            if (parent != null) parent.mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file.toFile()))) {
                out.writeObject(this);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---------- security ----------

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(("ikimina-salt:" + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public Member login(String username, String password) {
        for (Member m : members) {
            if (m.active && m.username != null && m.username.equalsIgnoreCase(username)
                    && m.passHash.equals(hash(password))) {
                return m;
            }
        }
        return null;
    }

    // ---------- members ----------

    public Member addMember(String name, String phone, Role role, String username, String password) {
        if (name == null || blank(name)) throw new IllegalArgumentException("Name is required");
        if (username == null || blank(username)) throw new IllegalArgumentException("Username is required");
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters");
        for (Member m : members) {
            if (m.username.equalsIgnoreCase(username)) throw new IllegalArgumentException("Username already taken");
        }
        Member m = new Member();
        m.id = nextId++;
        m.name = name.trim();
        m.phone = phone == null ? "" : phone.trim();
        m.role = role;
        m.username = username.trim();
        m.passHash = hash(password);
        members.add(m);
        save();
        return m;
    }

    public void setActive(int memberId, boolean active) {
        Member m = member(memberId);
        if (m != null) { m.active = active; save(); }
    }

    public Member member(int id) {
        for (Member m : members) if (m.id == id) return m;
        return null;
    }

    public String memberName(int id) {
        Member m = member(id);
        return m == null ? "?" : m.name;
    }

    public List<Member> members() { return Collections.unmodifiableList(members); }

    public List<Member> activeMembers() {
        return members.stream().filter(m -> m.active).collect(Collectors.toList());
    }

    // ---------- contributions ----------

    public Contribution addContribution(int memberId, double amount, LocalDate date) {
        requireMember(memberId);
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        Contribution c = new Contribution();
        c.id = nextId++;
        c.memberId = memberId;
        c.amount = amount;
        c.date = date == null ? LocalDate.now() : date;
        contributions.add(c);
        save();
        return c;
    }

    public List<Contribution> contributions() { return Collections.unmodifiableList(contributions); }

    public double totalContributions(int memberId) {
        return contributions.stream().filter(c -> c.memberId == memberId).mapToDouble(c -> c.amount).sum();
    }

    public double totalContributions() {
        return contributions.stream().mapToDouble(c -> c.amount).sum();
    }

    // ---------- loans ----------

    /** Funds available to lend: all contributions + repayments received - principal already lent. */
    public double availableFunds() {
        double lent = loans.stream().mapToDouble(l -> l.principal).sum();
        double repaid = repayments.stream().mapToDouble(r -> r.amount).sum();
        double finesPaid = fines.stream().filter(f -> f.paid).mapToDouble(f -> f.amount).sum();
        return totalContributions() + repaid + finesPaid - lent;
    }

    public Loan issueLoan(int memberId, double principal, double ratePercent, int months, LocalDate date) {
        requireMember(memberId);
        if (principal <= 0) throw new IllegalArgumentException("Loan amount must be positive");
        if (months <= 0) throw new IllegalArgumentException("Duration must be at least 1 month");
        if (ratePercent < 0) throw new IllegalArgumentException("Interest cannot be negative");
        if (principal > availableFunds()) {
            throw new IllegalArgumentException(String.format("Not enough funds. Available: %.0f", availableFunds()));
        }
        if (loanBalanceForMember(memberId) > 0.005) {
            throw new IllegalArgumentException("Member still has an unpaid loan");
        }
        Loan l = new Loan();
        l.id = nextId++;
        l.memberId = memberId;
        l.principal = principal;
        l.ratePercent = ratePercent;
        l.months = months;
        l.issued = date == null ? LocalDate.now() : date;
        l.dueDate = l.issued.plusMonths(months);
        loans.add(l);
        save();
        return l;
    }

    public Loan loan(int id) {
        for (Loan l : loans) if (l.id == id) return l;
        return null;
    }

    public List<Loan> loans() { return Collections.unmodifiableList(loans); }

    public double repaid(int loanId) {
        return repayments.stream().filter(r -> r.loanId == loanId).mapToDouble(r -> r.amount).sum();
    }

    public double loanBalance(Loan l) { return Math.max(0, l.totalDue() - repaid(l.id)); }

    public double loanBalanceForMember(int memberId) {
        return loans.stream().filter(l -> l.memberId == memberId).mapToDouble(this::loanBalance).sum();
    }

    public Repayment addRepayment(int loanId, double amount, LocalDate date) {
        Loan l = loan(loanId);
        if (l == null) throw new IllegalArgumentException("Loan not found");
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount > loanBalance(l) + 0.005) {
            throw new IllegalArgumentException(String.format("Amount exceeds balance of %.0f", loanBalance(l)));
        }
        Repayment r = new Repayment();
        r.id = nextId++;
        r.loanId = loanId;
        r.amount = amount;
        r.date = date == null ? LocalDate.now() : date;
        repayments.add(r);
        save();
        return r;
    }

    public List<Repayment> repayments() { return Collections.unmodifiableList(repayments); }

    // ---------- fines ----------

    public Fine addFine(int memberId, double amount, String reason, LocalDate date) {
        requireMember(memberId);
        if (amount <= 0) throw new IllegalArgumentException("Fine must be positive");
        Fine f = new Fine();
        f.id = nextId++;
        f.memberId = memberId;
        f.amount = amount;
        f.reason = reason == null ? "" : reason;
        f.date = date == null ? LocalDate.now() : date;
        fines.add(f);
        save();
        return f;
    }

    public void markFinePaid(int fineId) {
        for (Fine f : fines) if (f.id == fineId) { f.paid = true; save(); return; }
    }

    public List<Fine> fines() { return Collections.unmodifiableList(fines); }

    /**
     * Applies a fine to every overdue loan that has not been fined for the current overdue month count.
     * Returns the number of fines created.
     */
    public int applyOverdueFines(LocalDate today) {
        int created = 0;
        for (Loan l : loans) {
            if (loanBalance(l) <= 0.005 || !today.isAfter(l.dueDate)) continue;
            long monthsLate = Math.max(1, ChronoUnit.MONTHS.between(l.dueDate, today) + 1);
            String tag = "Overdue loan #" + l.id + " (month " + monthsLate + ")";
            boolean exists = fines.stream().anyMatch(f -> f.reason.equals(tag));
            if (!exists) {
                addFine(l.memberId, FINE_PER_LATE_MONTH, tag, today);
                created++;
            }
        }
        return created;
    }

    // ---------- queries used by the reports, the dashboard and the eligibility score ----------

    public List<Contribution> contributionsOf(int memberId) {
        return contributions.stream().filter(c -> c.memberId == memberId).collect(Collectors.toList());
    }

    public List<Loan> loansOf(int memberId) {
        return loans.stream().filter(l -> l.memberId == memberId).collect(Collectors.toList());
    }

    public List<Fine> finesOf(int memberId) {
        return fines.stream().filter(f -> f.memberId == memberId).collect(Collectors.toList());
    }

    public double unpaidFines(int memberId) {
        return fines.stream().filter(f -> f.memberId == memberId && !f.paid).mapToDouble(f -> f.amount).sum();
    }

    public double totalLent() { return loans.stream().mapToDouble(l -> l.principal).sum(); }

    public double totalRepaid() { return repayments.stream().mapToDouble(r -> r.amount).sum(); }

    public double outstandingLoans() { return loans.stream().mapToDouble(this::loanBalance).sum(); }

    public double finesCollected() { return fines.stream().filter(f -> f.paid).mapToDouble(f -> f.amount).sum(); }

    public double finesUnpaid() { return fines.stream().filter(f -> !f.paid).mapToDouble(f -> f.amount).sum(); }

    public int openLoanCount() {
        int n = 0;
        for (Loan l : loans) if (loanBalance(l) > 0.005) n++;
        return n;
    }

    public int overdueLoanCount(LocalDate today) {
        int n = 0;
        for (Loan l : loans) if (loanBalance(l) > 0.005 && today.isAfter(l.dueDate)) n++;
        return n;
    }

    // ---------- dashboard statistics ----------

    /** The last {@code months} calendar months up to and including today, oldest first. */
    public List<YearMonth> lastMonths(int months, LocalDate today) {
        List<YearMonth> out = new ArrayList<>();
        YearMonth now = YearMonth.from(today);
        for (int i = months - 1; i >= 0; i--) out.add(now.minusMonths(i));
        return out;
    }

    public double[] contributionsByMonth(List<YearMonth> months) {
        double[] sums = new double[months.size()];
        for (Contribution c : contributions) add(sums, months, c.date, c.amount);
        return sums;
    }

    public double[] loansIssuedByMonth(List<YearMonth> months) {
        double[] sums = new double[months.size()];
        for (Loan l : loans) add(sums, months, l.issued, l.principal);
        return sums;
    }

    public double[] repaymentsByMonth(List<YearMonth> months) {
        double[] sums = new double[months.size()];
        for (Repayment r : repayments) add(sums, months, r.date, r.amount);
        return sums;
    }

    private static void add(double[] sums, List<YearMonth> months, LocalDate date, double amount) {
        int i = months.indexOf(YearMonth.from(date));
        if (i >= 0) sums[i] += amount;
    }

    /** Active members with the highest total contributions, best first. */
    public List<MemberTotal> topSavers(int n) {
        List<MemberTotal> all = new ArrayList<>();
        for (Member m : activeMembers()) all.add(new MemberTotal(m.id, m.name, totalContributions(m.id)));
        all.sort((a, b) -> Double.compare(b.total, a.total));
        return new ArrayList<>(all.subList(0, Math.min(n, all.size())));
    }

    // ---------- loan eligibility ----------

    public Eligibility eligibility(int memberId) { return eligibility(memberId, LocalDate.now()); }

    /**
     * Score out of 100 built from three things the treasurer can explain to the member:
     * saving consistency (40), repayment record (40) and unpaid fines (20).
     * The maximum loan is the member's savings times 3, 2 or 1 depending on the score,
     * never more than the cash available, and nothing while a loan is still open.
     */
    public Eligibility eligibility(int memberId, LocalDate today) {
        Eligibility e = new Eligibility();
        e.memberId = memberId;
        e.savings = totalContributions(memberId);

        Set<YearMonth> months = new HashSet<>();
        for (Contribution c : contributions) if (c.memberId == memberId) months.add(YearMonth.from(c.date));
        e.savingMonths = months.size();

        for (Loan l : loans) {
            if (l.memberId != memberId) continue;
            if (loanBalance(l) <= 0.005) {
                LocalDate last = l.issued;
                for (Repayment r : repayments) if (r.loanId == l.id && r.date.isAfter(last)) last = r.date;
                e.judgedLoans++;
                if (!last.isAfter(l.dueDate)) e.onTimeLoans++;
            } else {
                e.hasOpenLoan = true;
                if (today.isAfter(l.dueDate)) e.judgedLoans++;   // overdue counts as late
            }
        }
        for (Fine f : fines) if (f.memberId == memberId && !f.paid) e.unpaidFines++;

        e.consistencyPoints = (int) Math.round(Math.min(e.savingMonths, 6) / 6.0 * 40);
        e.repaymentPoints = e.judgedLoans == 0 ? 25 : (int) Math.round(40.0 * e.onTimeLoans / e.judgedLoans);
        e.finePoints = Math.max(0, 20 - 5 * e.unpaidFines);
        e.score = Math.min(100, e.consistencyPoints + e.repaymentPoints + e.finePoints);

        if (e.score >= 80) { e.level = Eligibility.Level.EXCELLENT; e.multiplier = 3; }
        else if (e.score >= 60) { e.level = Eligibility.Level.GOOD; e.multiplier = 2; }
        else if (e.score >= 40) { e.level = Eligibility.Level.FAIR; e.multiplier = 1; }
        else { e.level = Eligibility.Level.LOW; e.multiplier = 0; }

        double cap = Math.max(0, availableFunds());
        e.maxLoan = e.hasOpenLoan ? 0 : Math.floor(Math.min(e.savings * e.multiplier, cap));
        return e;
    }

    // ---------- end-of-cycle payout ----------

    public Payout payout() {
        Payout p = new Payout();
        p.totalContributions = totalContributions();
        p.finesCollected = finesCollected();
        for (Loan l : loans) {
            double interest = l.totalDue() - l.principal;
            double paid = Math.min(repaid(l.id), l.totalDue());
            double interestReceived = Math.max(0, paid - l.principal);   // earned once principal is back
            p.interestEarned += Math.min(interest, interestReceived);
        }
        double profit = p.profit();
        for (Member m : activeMembers()) {
            Payout.Row r = new Payout.Row();
            r.member = m;
            r.contributed = totalContributions(m.id);
            r.share = p.totalContributions == 0 ? 0 : profit * r.contributed / p.totalContributions;
            r.owed = loanBalanceForMember(m.id);
            p.rows.add(r);
        }
        return p;
    }

    private static boolean blank(String s) { return s == null || s.trim().isEmpty(); }

    private void requireMember(int memberId) {
        Member m = member(memberId);
        if (m == null || !m.active) throw new IllegalArgumentException("Member not found or inactive");
    }
}
