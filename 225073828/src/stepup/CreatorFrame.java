package stepup;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Content creator: submit videos and follow their status and payment. */
public class CreatorFrame extends JFrame {

    private final int userId;
    private final JTextField title = new JTextField(24);
    private final JTextField link = new JTextField(24);
    private final JComboBox<String> category = new JComboBox<>();
    private final JTable videos = Ui.table();
    private final JLabel total = new JLabel();

    public CreatorFrame(int userId, String name) {
        super("Step Up Media - Content Creator");
        this.userId = userId;

        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> chooseFile());
        JPanel linkRow = new JPanel(new BorderLayout(6, 0));
        linkRow.add(link, BorderLayout.CENTER);
        linkRow.add(browse, BorderLayout.EAST);

        JButton submit = new JButton("Submit video");
        submit.addActionListener(e -> submit());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> load());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refresh);
        buttons.add(submit);

        JPanel form = new JPanel(new BorderLayout());
        form.setBorder(BorderFactory.createTitledBorder("Submit a new video"));
        form.add(Ui.form("Title", title, "Category", category, "Video link or file", linkRow),
                BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        body.add(form, BorderLayout.NORTH);
        body.add(new JScrollPane(videos), BorderLayout.CENTER);
        body.add(total, BorderLayout.SOUTH);

        add(Ui.header(this, "Welcome, " + name), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        loadCategories();
        load();
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            link.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void loadCategories() {
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement("SELECT name FROM categories ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                category.addItem(rs.getString("name"));
            }
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void load() {
        try {
            Database.showInTable(videos,
                    "SELECT v.video_id AS 'ID', v.title AS 'Title', c.name AS 'Category', "
                  + "v.status AS 'Status', DATE(v.submitted_at) AS 'Submitted', "
                  + "IFNULL(p.amount, 'Not paid') AS 'Payment' "
                  + "FROM videos v JOIN categories c ON c.category_id = v.category_id "
                  + "LEFT JOIN payments p ON p.video_id = v.video_id "
                  + "WHERE v.creator_id = ? ORDER BY v.video_id DESC", userId);
            BigDecimal paid = Database.number(
                    "SELECT SUM(amount) FROM payments WHERE user_id = ?", userId);
            total.setText("Total money received: " + Ui.money(paid));
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void submit() {
        String videoTitle = title.getText().trim();
        String videoLink = link.getText().trim();
        if (videoTitle.isEmpty() || videoLink.isEmpty() || category.getSelectedItem() == null) {
            Ui.warn(this, "Fill in the title, the category and the video link.");
            return;
        }
        try {
            Database.update("INSERT INTO videos (creator_id, title, category_id, video_link) "
                    + "VALUES (?, ?, (SELECT category_id FROM categories WHERE name = ?), ?)",
                    userId, videoTitle, category.getSelectedItem(), videoLink);
            title.setText("");
            link.setText("");
            load();
            Ui.info(this, "Video submitted. The administrator will check it.");
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }
}
