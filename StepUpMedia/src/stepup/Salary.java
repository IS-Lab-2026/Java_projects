package stepup;

/**
 * The salary rule, kept in one place so every window calculates it the same way.
 *
 *   MONTHLY employee: salary = the agreed amount
 *   HOURLY employee : salary = hours worked in the month x amount per hour
 *
 * The ? is the month, for example 2026-12. "e" is the employees table.
 */
public class Salary {

    public static final String HOURS =
            "(SELECT IFNULL(SUM(w.hours), 0) FROM work_hours w "
          + "WHERE w.employee_id = e.employee_id AND DATE_FORMAT(w.work_date, '%Y-%m') = ?)";

    public static final String FORMULA =
            "ROUND(IF(e.pay_type = 'MONTHLY', 1, " + HOURS + ") * e.pay_amount, 2)";
}
