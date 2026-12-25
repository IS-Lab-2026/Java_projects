package beyond;

import java.security.*;
import java.util.HexFormat;
import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import static beyond.DatabaseConnection.*;

public record User(int id,String name,String district,String role) {
    private static byte[] hash(String password,byte[] salt) throws Exception {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(new PBEKeySpec(password.toCharArray(),salt,600000,256)).getEncoded();
    }

    static void register(String name,String phone,String district,String username,String password) throws Exception {
        if(password.length()<8) throw new Exception("Use at least 8 characters for your password.");
        byte[] salt=new byte[16];
        new SecureRandom().nextBytes(salt);
        var hex=HexFormat.of();
        String saved=hex.formatHex(salt)+":"+hex.formatHex(hash(password,salt));
        update("INSERT INTO users(full_name,phone,district,username,password_hash,role) VALUES(?,?,?,?,?,'User')",
                name,phone,district,username,saved);
    }

    static User login(String username,String password,String role) throws Exception {
        var m=query("SELECT user_id,full_name,district,password_hash FROM users WHERE username=? AND role=?",username,role);
        if(m.getRowCount()==1) {
            String[] pair=m.getValueAt(0,3).toString().split(":");
            var hex=HexFormat.of();
            if(MessageDigest.isEqual(hash(password,hex.parseHex(pair[0])),hex.parseHex(pair[1])))
                return new User((int)m.getValueAt(0,0),m.getValueAt(0,1).toString(),m.getValueAt(0,2).toString(),role);
        }
        throw new Exception("Check your username, password and login type.");
    }
}
