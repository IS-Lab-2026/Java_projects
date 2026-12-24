
package model;

public class Credential {

    private int id;
    private String webName;
    private String encryptedPassword;
    private String salt;
    private String iv;

    public Credential(int id, String webName,
                      String encryptedPassword,
                      String salt, String iv) {

        this.id = id;
        this.webName = webName;
        this.encryptedPassword = encryptedPassword;
        this.salt = salt;
        this.iv = iv;
    }

    public int getId() {
        return id;
    }

    public String getWebName() {
        return webName;
    }

    public String getEncryptedPassword() {
        return encryptedPassword;
    }

    public String getSalt() {
        return salt;
    }

    public String getIv() {
        return iv;
    }
}

