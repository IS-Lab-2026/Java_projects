package com.studymate.view;

import com.studymate.controller.StudyMateController;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final StudyMateController controller;
    private final JLabel subjects=new JLabel("0"), assignments=new JLabel("0"), completed=new JLabel("0"), pending=new JLabel("0");
    public DashboardPanel(StudyMateController controller){
        this.controller=controller; setBackground(UiStyle.PALE); setLayout(new BorderLayout(16,16));
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        JLabel heading=new JLabel("Your academic overview"); heading.setFont(new Font("SansSerif",Font.BOLD,22)); heading.setForeground(UiStyle.NAVY);
        JPanel top=new JPanel(new BorderLayout()); top.setOpaque(false); top.add(heading,BorderLayout.NORTH);
        top.add(new JLabel("Keep track of your subjects, assignment deadlines, and study time in one place."),BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        JPanel cards=new JPanel(new GridLayout(2,2,16,16)); cards.setOpaque(false);
        cards.add(card("SUBJECTS",subjects)); cards.add(card("ASSIGNMENTS",assignments));
        cards.add(card("COMPLETED",completed)); cards.add(card("PENDING",pending)); add(cards,BorderLayout.CENTER);
        JTextArea info=new JTextArea("Getting started\n1. Add the subjects you are taking.\n2. Enter your assignments and their due dates.\n3. Record the times when you are free to study and the times when you are busy.\n4. Open the Study timetable tab to generate suggested study sessions.\n\nThe timetable is based on the information you enter. Review the suggestions and adjust them to fit your schedule.");
        info.setEditable(false); info.setFont(UiStyle.NORMAL); info.setBackground(Color.WHITE); info.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        add(info,BorderLayout.SOUTH); refresh();
    }
    private JPanel card(String name,JLabel value){
        JPanel p=new JPanel(new BorderLayout(5,8)); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220,229,236)),BorderFactory.createEmptyBorder(18,20,18,20)));
        JLabel label=new JLabel(name); label.setForeground(UiStyle.BLUE); label.setFont(UiStyle.BOLD);
        value.setFont(new Font("SansSerif",Font.BOLD,32)); value.setForeground(UiStyle.NAVY);
        p.add(label,BorderLayout.NORTH); p.add(value,BorderLayout.CENTER); return p;
    }
    public void refresh(){try{int a=controller.assignmentCount(),c=controller.completedCount();subjects.setText(""+controller.subjectCount());assignments.setText(""+a);completed.setText(""+c);pending.setText(""+(a-c));}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Dashboard error",JOptionPane.ERROR_MESSAGE);}}
}
