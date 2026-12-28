package celts;

import static celts.InputValidator.*;

import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

final class UserDAO {
  static String hash(char[] pass, String salt) throws Exception {
    var hex = HexFormat.of();
    if (salt == null) {
      byte[] bytes = new byte[16];
      new SecureRandom().nextBytes(bytes);
      salt = hex.formatHex(bytes);
    }
    var spec = new PBEKeySpec(pass, hex.parseHex(salt), 600000, 256);
    try {
      return salt
          + ":"
          + hex.formatHex(
              SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                  .generateSecret(spec)
                  .getEncoded());
    } finally {
      spec.clearPassword();
      Arrays.fill(pass, '\0');
    }
  }

  static Session login(DBConnection d, String login, char[] password, boolean admin)
      throws Exception {
    var t =
        d.query(
            "SELECT username,password_hash,COALESCE(b.full_name,'Admin'),COALESCE(b.id,0) FROM"
                + " users u LEFT JOIN borrowers b ON b.id=u.borrower WHERE username=? AND role=?",
            login.strip(),
            admin ? "Admin" : "Student");
    String error = "Check the account type, login and password.";
    check(t.getRowCount() == 1, error);
    String stored = t.getValueAt(0, 1).toString();
    check(
        MessageDigest.isEqual(stored.getBytes(), hash(password, stored.split(":")[0]).getBytes()),
        error);
    return new Session(
        t.getValueAt(0, 0).toString(),
        t.getValueAt(0, 2).toString(),
        Integer.parseInt(t.getValueAt(0, 3).toString()),
        admin);
  }

  static String secret(char[] pass, char[] confirm) throws Exception {
    check(
        pass.length >= 8 && Arrays.equals(pass, confirm),
        "Use matching passwords of at least 8 characters.");
    return hash(pass, null);
  }

  static void register(
      DBConnection d, String reg, String name, String dep, String tel, char[] pass, char[] confirm)
      throws Exception {
    reg = text(reg, 32);
    check(
        reg.matches("[A-Za-z0-9][A-Za-z0-9/-]{2,31}") && !reg.equalsIgnoreCase("admin"),
        "Use 3–32 letters, digits, / or - for registration.");
    String h = secret(pass, confirm);
    d.update(
        "INSERT INTO borrowers(reg,full_name,department,phone,kind) VALUES(?,?,?,?,'Student')",
        reg,
        text(name, 100),
        text(dep, 100),
        phone(tel));
    d.update(
        "INSERT INTO users(username,password_hash,role,borrower)"
            + " VALUES(?,?,'Student',LAST_INSERT_ID())",
        reg,
        h);
  }
}
