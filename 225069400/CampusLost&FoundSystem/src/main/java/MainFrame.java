import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {

    private JComboBox<String> typeBox;
    private JTextField nameTxt;
    private JTextField categoryTxt;
    private JTextField locationTxt;
    private JTextField dateTxt;
    private JTextField contactTxt;
    private JTextField searchTxt;

    private JButton submitBtn;
    private JButton clearFormBtn;
    private JButton searchBtn;
    private JButton matchBtn;
    private JButton returnBtn;
    private JButton clearAllBtn;

    private DefaultListModel<String> lostModel;
    private DefaultListModel<String> foundModel;
    private JList<String> lostList;
    private JList<String> foundList;

    public MainFrame() {
        setTitle("Campus Lost and Found Matching System");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Campus Lost & Found Matching System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(33, 47, 61));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(titleLabel, BorderLayout.NORTH);

    
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 8, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Report Lost / Found Item"));
        formPanel.setPreferredSize(new Dimension(340, 0));

        String[] types = {"Lost", "Found"};
        typeBox = new JComboBox<>(types);
        nameTxt = new JTextField();
        categoryTxt = new JTextField();
        locationTxt = new JTextField();
        dateTxt = new JTextField();
        contactTxt = new JTextField();

        submitBtn = makeButton("Submit Report", new Color(39, 174, 96));
        clearFormBtn = makeButton("Clear Form", new Color(127, 140, 141));

        formPanel.add(new JLabel("Report Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("Item Name:"));
        formPanel.add(nameTxt);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryTxt);
        formPanel.add(new JLabel("Location:"));
        formPanel.add(locationTxt);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateTxt);
        formPanel.add(new JLabel("Contact Info:"));
        formPanel.add(contactTxt);
        formPanel.add(submitBtn);
        formPanel.add(clearFormBtn);

        add(formPanel, BorderLayout.WEST);

      
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(5, 5, 5, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Items"));
        searchTxt = new JTextField();
        searchBtn = makeButton("Search", new Color(41, 128, 185));
        searchPanel.add(searchTxt, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        JPanel listsPanel = new JPanel(new GridLayout(1, 2, 10, 0));

        lostModel = new DefaultListModel<>();
        lostList = new JList<>(lostModel);
        JScrollPane lostScroll = new JScrollPane(lostList);
        lostScroll.setBorder(BorderFactory.createTitledBorder("Lost Items"));

        foundModel = new DefaultListModel<>();
        foundList = new JList<>(foundModel);
        JScrollPane foundScroll = new JScrollPane(foundList);
        foundScroll.setBorder(BorderFactory.createTitledBorder("Found Items"));

        listsPanel.add(lostScroll);
        listsPanel.add(foundScroll);
        centerPanel.add(listsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        matchBtn = makeButton("Match Selected Items", new Color(142, 68, 173));
        returnBtn = makeButton("Mark as Returned", new Color(230, 126, 34));
        clearAllBtn = makeButton("Clear All Items", new Color(192, 57, 43));

        bottomPanel.add(matchBtn);
        bottomPanel.add(returnBtn);
        bottomPanel.add(clearAllBtn);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        return b;
    }

    public String getReportType() {
        return typeBox.getSelectedItem().toString();
    }

    public String getItemName() {
        return nameTxt.getText().trim();
    }

    public String getCategory() {
        return categoryTxt.getText().trim();
    }

    public String getItemLocation() {
        return locationTxt.getText().trim();
    }

    public String getDate() {
        return dateTxt.getText().trim();
    }

    public String getContact() {
        return contactTxt.getText().trim();
    }

    public String getSearchQuery() {
        return searchTxt.getText().trim();
    }

    public void clearForm() {
        nameTxt.setText("");
        categoryTxt.setText("");
        locationTxt.setText("");
        dateTxt.setText("");
        contactTxt.setText("");
        typeBox.setSelectedIndex(0);
    }

    public DefaultListModel<String> getLostListModel() {
        return lostModel;
    }

    public DefaultListModel<String> getFoundListModel() {
        return foundModel;
    }

    public int getSelectedLostIndex() {
        return lostList.getSelectedIndex();
    }

    public int getSelectedFoundIndex() {
        return foundList.getSelectedIndex();
    }

    public void addSubmitListener(ActionListener al) {
        submitBtn.addActionListener(al);
    }

    public void addClearFormListener(ActionListener al) {
        clearFormBtn.addActionListener(al);
    }

    public void addSearchListener(ActionListener al) {
        searchBtn.addActionListener(al);
    }

    public void addMatchListener(ActionListener al) {
        matchBtn.addActionListener(al);
    }

    public void addReturnListener(ActionListener al) {
        returnBtn.addActionListener(al);
    }

    public void addClearAllListener(ActionListener al) {
        clearAllBtn.addActionListener(al);
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}
