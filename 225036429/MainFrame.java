package com.studymate.view;

import com.studymate.controller.StudyMateController;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final StudyMateController controller;
    private final JLabel status=new JLabel("  Ready");
    private final DashboardPanel dashboard;

    public MainFrame(StudyMateController controller) {
        this.controller=controller;
        setTitle("StudyMate | Plan your work. Make time to study. Stay on track.");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980,650));
        setSize(1120,740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiStyle.PALE);
        setLayout(new BorderLayout());

        JPanel header=new JPanel(new BorderLayout());
        header.setBackground(UiStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18,24,18,24));
        JLabel title=new JLabel("StudyMate");
        title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif",Font.BOLD,26));
        JLabel subtitle=new JLabel("Plan your work. Make time to study. Stay on track.");
        subtitle.setForeground(new Color(210,225,236));
        JPanel words=new JPanel(); words.setOpaque(false); words.setLayout(new BoxLayout(words,BoxLayout.Y_AXIS));
        words.add(title); words.add(subtitle); header.add(words,BorderLayout.WEST);
        add(header,BorderLayout.NORTH);

        JTabbedPane tabs=new JTabbedPane();
        dashboard=new DashboardPanel(controller);
        tabs.addTab("Dashboard",dashboard);
        tabs.addTab("Subjects",new SubjectsPanel(controller,this::refreshDashboard));
        tabs.addTab("Assignments",new AssignmentsPanel(controller,this::refreshDashboard));
        tabs.addTab("Availability",new AvailabilityPanel(controller));
        tabs.addTab("Study timetable",new SessionsPanel(controller));
        add(tabs,BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        status.setForeground(UiStyle.TEXT); add(status,BorderLayout.SOUTH);
    }
    private void refreshDashboard(){dashboard.refresh();}
}
