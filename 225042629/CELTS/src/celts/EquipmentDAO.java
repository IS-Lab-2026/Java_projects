package celts;

import static celts.InputValidator.*;

final class EquipmentDAO {
  static final String list =
      "SELECT id AS ID,code AS Code,item AS Item,category AS Category,item_condition AS"
          + " `Condition`,availability AS Status FROM inventory ORDER BY code";

  static void save(
      DBConnection d,
      Session u,
      int key,
      String code,
      String name,
      String cat,
      String condition,
      boolean maintenance)
      throws Exception {
    u.requireAdmin();
    code = text(code, 32);
    name = text(name, 100);
    cat = text(cat, 60);
    condition = text(condition, 60);
    if (key == 0)
      d.update(
          "INSERT INTO equipment(code,item,category,item_condition,maintenance) VALUES(?,?,?,?,?)",
          code,
          name,
          cat,
          condition,
          maintenance);
    else {
      String state = new LoanDAO(d, u).lock(key);
      check(
          !maintenance || state.equals("Available") || state.equals("Maintenance"),
          "Return the item or clear the reservation first.");
      d.update(
          "UPDATE equipment SET code=?,item=?,category=?,item_condition=?,maintenance=? WHERE id=?",
          code,
          name,
          cat,
          condition,
          maintenance,
          key);
    }
  }

  static void remove(DBConnection d, Session u, int id) throws Exception {
    u.requireAdmin();
    new LoanDAO(d, u).lock(id);
    check(
        d.id("SELECT COUNT(*) FROM loans WHERE equipment=?", id)
                + d.id("SELECT COUNT(*) FROM requests WHERE equipment=?", id)
            == 0,
        "This item has lending or request history and cannot be deleted.");
    d.update("DELETE FROM equipment WHERE id=?", id);
  }
}
