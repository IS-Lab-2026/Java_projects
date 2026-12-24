package com.studymate.view;

import com.studymate.controller.StudyMateController;
import com.studymate.model.StudySession;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SessionsPanel extends JPanel {
    private final StudyMateController c;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Study task","Date","Start","End","Status"},0){public boolean isCellEditable(int r,int col){return false;}};
    private final JTable table=new JTable(model);
    public SessionsPanel(StudyMateController c){this.c=c;setLayout(new BorderLayout(10,10));setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel h=new JLabel("Suggested study timetable");h.setFont(new Font("SansSerif",Font.BOLD,20));add(h,BorderLayout.NORTH);table.setRowHeight(26);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel b=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton generate=new JButton("Generate suggestions"),del=new JButton("Delete selected"),refresh=new JButton("Refresh");
        generate.addActionListener(e->generate());del.addActionListener(e->delete());refresh.addActionListener(e->load());b.add(generate);b.add(del);b.add(refresh);add(b,BorderLayout.SOUTH);load();}
    private void generate(){try{int n=c.generatePlan();load();JOptionPane.showMessageDialog(this,n+" study session(s) generated. Review the suggested timetable and adjust your plan if needed.");}
        catch(Exception ex){error(ex);}}
    private void delete(){int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a session.");return;}try{c.deleteSession((int)model.getValueAt(r,0));load();}catch(Exception ex){error(ex);}}
    private void load(){try{model.setRowCount(0);for(StudySession s:c.getSessions())model.addRow(new Object[]{s.getId(),s.getTitle(),s.getDate(),s.getStartTime(),s.getEndTime(),s.isCompleted()?"Completed":"Suggested"});}catch(Exception ex){error(ex);}}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Planning error",JOptionPane.ERROR_MESSAGE);}
}
