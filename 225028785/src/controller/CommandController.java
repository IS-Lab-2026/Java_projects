
package controller;
import model.Credential;
import model.UserDAO;
import model.VaultDAO;
import java.util.Arrays;
import model.VaultCrypto;
public class CommandController {

    private UserDAO userDAO;
    private int userId;
    private VaultDAO vaultDAO;
    private String currentState = "NORMAL";
    private String username;
    private String password; 
    private char[] masterPassword;
    private String websiteName;

    public CommandController() {
        userDAO = new UserDAO();
        vaultDAO = new VaultDAO();
    }

    public String processCommand(String command) {

        command = command.trim();

        if (currentState.equals("NORMAL")) {

            switch (command.toLowerCase()) {

                case "help":
                    return """
                           Available CRUX commands:

                           help     - Show available commands
                           register - Create an account
                           login    - Log into CRUX
                           clear    - Clear terminal
                           exit     - Close CRUX
                           """;

                case "register":
                    currentState = "REGISTER_USERNAME";
                    return "Enter username:";

                case "login":
                    currentState = "LOGIN_USERNAME";
                    return "Enter username:";

                case "clear":
                    return "CLEAR";

                case "exit":
                    return "EXIT";

                case "":
                    return "";

                default:
                    return "Command not found: " + command;
            }
        }

        if (currentState.equals("REGISTER_USERNAME")) {
            username = command;
            currentState = "REGISTER_PASSWORD";
            return "Enter password:";
        }  if (currentState.equals("REGISTER_PASSWORD")) {

    try {
        userDAO.registerUser(username, command);
        currentState = "NORMAL";
        return "Account created successfully!";
    } catch (Exception e) {
        currentState = "NORMAL";
        return "Registration failed: " + e.getMessage();
    }
}

if (currentState.equals("LOGIN_PASSWORD")) {

    try {
        boolean authenticated = userDAO.loginUser(username, command);
if (authenticated) {
    userId = userDAO.getUserId(username);
    masterPassword = command.toCharArray();
    currentState = "VAULT";

    return "Welcome back, " + username + "!";
}

currentState = "NORMAL";
return "Invalid username or password.";} 
catch (Exception e) {
        currentState = "NORMAL";
        return "Login failed: " + e.getMessage();
    }
}


        if (currentState.equals("LOGIN_USERNAME")) {
            username = command;
            currentState = "LOGIN_PASSWORD";
            return "Enter password:";
        }
        if (currentState.equals("VAULT")) {

    switch (command.toLowerCase()) {

        case "help":
            return """
                   CRUX VAULT COMMANDS:

                   help     - Show vault commands
                   add      - Save a new account
                   list     - View saved accounts
                   reveal   - Reveal password by ID
                   logout   - Leave your vault
                   clear    - Clear terminal
                   exit     - Close CRUX
                   """;
        case "add":
            currentState = "ADD_WEBSITE";
            return "Enter website name:";
        case "reveal":
            currentState = "REVEAL_ID";
            return "Enter credential ID to reveal password:";

        case "list":
    try {
        var credentials = vaultDAO.listCredentials(userId);

        if (credentials.isEmpty()) {
            return "Your vault is empty. Use 'add' to save an account.";
        }

        StringBuilder output = new StringBuilder();

        output.append("YOUR SAVED ACCOUNTS\n");
        output.append("-------------------\n");

        for (String credential : credentials) {
            output.append(credential).append("\n");
        }

        output.append("\n")
              .append(credentials.size())
              .append(" credentials found.");

        return output.toString();

    } catch (Exception e) {
        return "Could not retrieve credentials: " + e.getMessage();
    }
        case "logout":
             if (masterPassword != null) {
              Arrays.fill(masterPassword, '\0');
              masterPassword = null;
                 }

                 username = null;
                userId = 0;
                 currentState = "NORMAL";

    return "Logged out successfully.";

        case "clear":
            return "CLEAR";

        case "exit":
            return "EXIT";

        default:
            return "Vault command not recognized: " + command;
    }
}if (currentState.equals("ADD_WEBSITE")) {
    websiteName = command;
    currentState = "ADD_PASSWORD";

    return "Enter website password:";
}

if (currentState.equals("ADD_PASSWORD")) {
    try {
        String salt = VaultCrypto.generateSalt();
        String iv = VaultCrypto.generateIV();

        String encryptedPassword = VaultCrypto.encrypt(
                command,
                masterPassword,
                salt,
                iv
        );

        boolean saved = vaultDAO.saveCredential(
                userId,
                websiteName,
                encryptedPassword,
                salt,
                iv
        );

        currentState = "VAULT";

        if (saved) {
            return "Credential saved successfully!";
        }

        return "Could not save credential.";

    } catch (Exception e) {
        currentState = "VAULT";
        return "Error saving credential: " + e.getMessage();
    }
}
if (currentState.equals("REVEAL_ID")) {

    try {
        int credentialId = Integer.parseInt(command);

        Credential credential =
                vaultDAO.getCredentialById(userId, credentialId);

        currentState = "VAULT";

        if (credential == null) {
            return "Credential not found in your vault.";
        }

        String decryptedPassword = VaultCrypto.decrypt(
                credential.getEncryptedPassword(),
                masterPassword,
                credential.getSalt(),
                credential.getIv()
        );

        return "Website: " + credential.getWebName()
                + "\nPassword: " + decryptedPassword;

    } catch (NumberFormatException e) {
        currentState = "VAULT";
        return "Invalid ID. Please enter a number.";

    } catch (Exception e) {
        currentState = "VAULT";
        return "Could not reveal password. Check your vault session.";
    }
}

        return "Unexpected input.";
    }
    public boolean isNormalState() {
    return currentState.equals("NORMAL");
}
public boolean isPasswordState() {
    return currentState.equals("REGISTER_PASSWORD")
            || currentState.equals("LOGIN_PASSWORD")
            || currentState.equals("ADD_PASSWORD");
}
public boolean isVaultState() {
    return currentState.equals("VAULT");
}

public String getPromptUsername() {
    return currentState.equals("VAULT") ? username : "guest";
}
}
