package celts;

import static celts.InputValidator.*;

final class BorrowerDAO {
  static void save(
      DBConnection d,
      Session user,
      int id,
      String reg,
      String name,
      String dept,
      String tel,
      String type)
      throws Exception {
    user.requireAdmin();
    reg = text(reg, 32);
    name = text(name, 100);
    dept = text(dept, 100);
    tel = phone(tel);
    if (id == 0) {
      check(!type.equals("Student"), "Use Register Student to create a student account.");
      d.update(
          "INSERT INTO borrowers(reg,full_name,department,phone,kind) VALUES(?,?,?,?,?)",
          reg,
          name,
          dept,
          tel,
          type);
    } else {
      String original = d.one("SELECT kind FROM borrowers WHERE id=? FOR UPDATE", id);
      if (original.equals("Student"))
        check(
            type.equals(original) && reg.equals(d.one("SELECT reg FROM borrowers WHERE id=?", id)),
            "Student registration number and type are fixed.");
      else check(!type.equals("Student"), "Create a separate student account.");
      d.update(
          "UPDATE borrowers SET reg=?,full_name=?,department=?,phone=?,kind=? WHERE id=?",
          reg,
          name,
          dept,
          tel,
          type,
          id);
    }
  }
}
