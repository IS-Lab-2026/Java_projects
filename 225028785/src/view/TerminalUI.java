package view;

import controller.CommandController;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class TerminalUI extends JFrame {
    private StringBuilder passwordBuffer = new StringBuilder();
    private boolean passwordMode = false;
    private JTextPane outputArea;
    private StyledDocument document;
    private CommandController controller = new CommandController();

    private int promptPosition;

    // Terminal colors
    private final Color GREEN = new Color(0, 255, 100);
    private final Color GREY = new Color(200, 200, 200);
    private final Color RED = new Color(255, 70, 70);
    private final Color CYAN = new Color(0, 220, 255);
    private final Color YELLOW = new Color(255, 220, 0);

    public TerminalUI() {

        setTitle("CRUX Terminal");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create terminal
        outputArea = new JTextPane();
        outputArea.setBackground(Color.BLACK);
        outputArea.setForeground(GREY);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 15));
        outputArea.setCaretColor(GREEN);
        outputArea.setEditable(true);

        document = outputArea.getStyledDocument();

        // Terminal layout
        setLayout(new BorderLayout());
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Welcome messages
        printText("CRUX PASSWORD MANAGER v1.0\n", GREEN);
        printText("Initializing terminal...\n", GREY);
        printText("System ready....\n\n", GREY);

        showPrompt();

        // Handle Enter key
        outputArea.getInputMap().put(
            KeyStroke.getKeyStroke("ENTER"), "executeCommand"
        ); outputArea.addKeyListener(new KeyAdapter() {

    @Override
    public void keyTyped(KeyEvent e) {

        if (passwordMode) {

            char character = e.getKeyChar();

            if (!Character.isISOControl(character)) {
                passwordBuffer.append(character);
                printText("*", YELLOW);
            }

            e.consume();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (passwordMode && e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {

            e.consume();

            if (passwordBuffer.length() > 0) {

                passwordBuffer.deleteCharAt(
                    passwordBuffer.length() - 1
                );

                try {
                    document.remove(document.getLength() - 1, 1);
                } catch (BadLocationException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
});

        outputArea.getActionMap().put(
            "executeCommand",
            new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    executeCommand();
                }
            }
        );

        setVisible(true);
        outputArea.requestFocusInWindow();
    }

    // Print text with a chosen color
    private void printText(String text, Color color) {

        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, color);

        try {
            document.insertString(
                document.getLength(), text, style
            );
        } catch (BadLocationException e) {
            e.printStackTrace();
        }

        outputArea.setCaretPosition(document.getLength());
    }

    // Display terminal prompt
   private void showPrompt() {

    String prompt = controller.getPromptUsername()
            + "@crux:~$ ";

    Color promptColor = controller.isVaultState()
            ? YELLOW
            : GREEN;

    printText(prompt, promptColor);

    promptPosition = document.getLength();

    SimpleAttributeSet inputStyle = new SimpleAttributeSet();

    StyleConstants.setForeground(inputStyle, GREEN);

    outputArea.setCharacterAttributes(inputStyle, true);
    outputArea.setCaretPosition(promptPosition);
}
    private String getEnteredCommand() {

    try {
        int end = document.getLength();

        String command = document.getText(
            promptPosition,
            end - promptPosition
        ).trim();

        printText("\n", GREY);

        return command;

    } catch (BadLocationException e) {
        e.printStackTrace();
        return "";
    }
}
// Execute entered command

private void executeCommand() {

    String command;

    if (passwordMode) {
        command = passwordBuffer.toString();
        passwordBuffer.setLength(0);
        passwordMode = false;
        printText("\n", GREY);
    } else {
        command = getEnteredCommand();
    }

    String response = controller.processCommand(command);

    if (response.equals("CLEAR")) {
        outputArea.setText("");
        showPrompt();
        return;
    }

    if (response.equals("EXIT")) {
        dispose();
        return;
    }

    printText(response + "\n", GREY);

    passwordMode = controller.isPasswordState();

    if (controller.isNormalState() || controller.isVaultState()) {
        showPrompt();
    } else {
        promptPosition = document.getLength();
        outputArea.setCaretPosition(document.getLength());
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TerminalUI());
    }
}
