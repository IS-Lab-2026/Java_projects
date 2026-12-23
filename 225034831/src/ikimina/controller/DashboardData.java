package ikimina.controller;

import java.time.YearMonth;
import java.util.List;

/** Everything the dashboard screen shows, already calculated. */
public class DashboardData {
    public int activeMembers;
    public int openLoans;
    public int overdueLoans;
    public double totalContributions;
    public double cashAvailable;
    public double outstandingLoans;
    public double unpaidFines;

    public List<YearMonth> months;
    public double[] contributionsPerMonth;
    public double[] loansIssuedPerMonth;
    public double[] repaymentsPerMonth;

    public List<String> saverNames;
    public double[] saverTotals;
}
