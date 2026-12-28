package celts;

import static celts.InputValidator.*;

import java.time.LocalDate;

final class LoanDAO {
  final DBConnection d;
  final Session user;

  LoanDAO(DBConnection db, Session u) {
    d = db;
    user = u;
  }

  String lock(int item) throws Exception {
    d.id("SELECT id FROM equipment WHERE id=? FOR UPDATE", item);
    return d.one("SELECT availability FROM inventory WHERE id=?", item);
  }

  void request(int item) throws Exception {
    check(!user.admin() && user.borrower() > 0, "Student account required.");
    check(lock(item).equals("Available"), "This item is unavailable.");
    check(
        d.id(
                "SELECT COUNT(*) FROM requests WHERE borrower=? AND equipment=? AND state IN"
                    + " ('Pending','Approved')",
                user.borrower(),
                item)
            == 0,
        "You already requested this item.");
    d.update("INSERT INTO requests(borrower,equipment) VALUES(?,?)", user.borrower(), item);
  }

  void review(int request, String state) throws Exception {
    user.requireAdmin();
    int item = d.id("SELECT equipment FROM requests WHERE id=?", request);
    String avail = lock(item);
    check(state.equals("Approved") || state.equals("Rejected"), "Invalid decision.");
    if (state.equals("Approved"))
      check(avail.equals("Available"), "Another loan or reservation blocks approval.");
    check(
        d.update(
                "UPDATE requests SET state=? WHERE id=? AND (state='Pending' OR (state='Approved'"
                    + " AND ?='Rejected'))",
                state,
                request,
                state)
            == 1,
        "Request already processed.");
  }

  void issue(int item, int borrower, LocalDate issued, LocalDate due) throws Exception {
    user.requireAdmin();
    check(
        !issued.isAfter(LocalDate.now()) && !due.isBefore(issued),
        "Issue date must be today or earlier. Due date must be on or after issue.");
    var state = lock(item);
    if (state.equals("Reserved")) {
      check(
          d.update(
                  "UPDATE requests SET state='Issued' WHERE equipment=? AND borrower=? AND"
                      + " state='Approved'",
                  item,
                  borrower)
              == 1,
          "Reserved for a different student.");
    } else check(state.equals("Available"), "This equipment is unavailable.");
    check(
        d.id("SELECT COUNT(*) FROM loans WHERE equipment=? AND returned>?", item, issued) == 0,
        "Issue date overlaps a previous loan.");
    d.update(
        "INSERT INTO loans(equipment,borrower,issued,due) VALUES(?,?,?,?)",
        item,
        borrower,
        issued,
        due);
    d.update(
        "UPDATE requests SET state=IF(borrower=?,'Issued','Rejected') WHERE equipment=? AND"
            + " state='Pending'",
        borrower,
        item);
  }

  void receive(int loan, LocalDate date, boolean maintenance) throws Exception {
    user.requireAdmin();
    int item = d.id("SELECT equipment FROM loans WHERE id=?", loan);
    lock(item);
    check(
        !date.isAfter(LocalDate.now())
            && d.update(
                    "UPDATE loans SET returned=? WHERE id=? AND returned IS NULL AND issued<=?",
                    date,
                    loan,
                    date)
                == 1,
        "Select an active loan and a return date between issue and today.");
    d.update("UPDATE equipment SET maintenance=? WHERE id=?", maintenance, item);
  }

  static final String loans =
      "SELECT l.id AS Loan,b.reg AS Borrower,b.full_name AS Name,e.code AS Code,e.item AS"
          + " Item,l.issued AS Issued,l.due AS Due,l.returned AS Returned,CASE WHEN l.returned IS"
          + " NOT NULL THEN 'Returned' WHEN l.due<CURDATE() THEN 'Overdue' ELSE 'Borrowed' END AS"
          + " Status FROM loans l JOIN equipment e ON e.id=l.equipment JOIN borrowers b ON"
          + " b.id=l.borrower ";
  static final String requests =
      "SELECT r.id AS ID,b.reg AS Student,b.full_name AS Name,e.code AS Code,e.item AS"
          + " Item,r.created_at AS Requested,r.state AS Status FROM requests r JOIN equipment e ON"
          + " e.id=r.equipment JOIN borrowers b ON b.id=r.borrower ";
}
