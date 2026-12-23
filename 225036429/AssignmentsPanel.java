package com.studymate.view;

import com.studymate.controller.StudyMateController;
import com.studymate.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AssignmentsPanel extends JPanel {
    private final StudyMateController c; private final Runnable changed;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Subject ID","Title","Due date","Hours","Priority","Status"},0){public boolean isCellEditable(int r,int col){return false;}};
    private final JTable table=new JTable(model);
    public AssignmentsPanel(StudyMateController c,Runnable changed){this.c=c;this.changed=changed;setLayout(new BorderLayout(10,10));setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel h=new JLabel("Assignment management");h.setFont(new Font("SansSerif",Font.BOLD,20));add(h,BorderLayout.NORTH);table.setRowHeight(26);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel b=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton add=new JButton("Add assignment"),edit=new JButton("Edit selected"),done=new JButton("Toggle complete"),del=new JButton("Delete"),refresh=new JButton("Refresh");
        add.addActionListener(e->edit(null));edit.addActionListener(e->edit(selected()));done.addActionListener(e->toggle());del.addActionListener(e->delete());refresh.addActionListener(e->load());
        for(JButton x:new JButton[]{add,edit,done,del,refresh})b.add(x);add(b,BorderLayout.SOUTH);load();}
    private Assignment selected(){int r=table.getSelectedRow();if(r<0)return null;int sid=(Integer)model.getValueAt(r,1);Integer subjectId=sid==0?null:sid;String status=(String)model.getValueAt(r,6);
        try{for(Assignment a:c.getAssignments())if(a.getId()==(int)model.getValueAt(r,0))return a;}catch(Exception ignored){}return null;}
    private void edit(Assignment old){List<Subject> subjects;try{subjects=c.getSubjects();}catch(Exception ex){error(ex);return;}
        JComboBox<String> subject=new JComboBox<>();subject.addItem("No subject");for(Subject s:subjects)subject.addItem(s.getId()+" | "+s.getName());
        JTextField title=new JTextField(old==null?"":old.getTitle()),due=new JTextField(old==null?"":old.getDueDate()),hours=new JTextField(old==null?"2":""+old.getEstimatedHours());
        JTextField desc=new JTextField(old==null?"":old.getDescription());JComboBox<String> priority=new JComboBox<>(new String[]{"HIGH","MEDIUM","LOW"});
        if(old!=null){for(int i=0;i<subject.getItemCount();i++)if(old.getSubjectId()!=null&&subject.getItemAt(i).startsWith(old.getSubjectId()+" | "))subject.setSelectedIndex(i);priority.setSelectedItem(old.getPriority());}
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Subject"));p.add(subject);p.add(new JLabel("Title *"));p.add(title);p.add(new JLabel("Description"));p.add(desc);p.add(new JLabel("Due date (YYYY-MM-DD) *"));p.add(due);p.add(new JLabel("Estimated hours"));p.add(hours);p.add(new JLabel("Priority"));p.add(priority);
        if(JOptionPane.showConfirmDialog(this,p,old==null?"Add assignment":"Edit assignment",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{if(title.getText().isBlank())throw new IllegalArgumentException("Title is required.");java.time.LocalDate.parse(due.getText().trim());double h=Double.parseDouble(hours.getText());if(h<=0)throw new IllegalArgumentException("Estimated hours must be positive.");
            Integer sid=null;String chosen=(String)subject.getSelectedItem();if(chosen!=null&&chosen.contains(" | "))sid=Integer.parseInt(chosen.substring(0,chosen.indexOf(" | ")));
            c.saveAssignment(new Assignment(old==null?0:old.getId(),sid,title.getText().trim(),desc.getText().trim(),due.getText().trim(),h,(String)priority.getSelectedItem(),old!=null&&old.isCompleted()));
            load();changed.run();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Check the values. Date format must be YYYY-MM-DD.\n"+ex.getMessage(),"Invalid assignment",JOptionPane.WARNING_MESSAGE);}}
    private void toggle(){Assignment a=selected();if(a==null){JOptionPane.showMessageDialog(this,"Select an assignment.");return;}try{c.completeAssignment(a.getId(),!a.isCompleted());load();changed.run();}catch(Exception ex){error(ex);}}
    private void delete(){Assignment a=selected();if(a==null){JOptionPane.showMessageDialog(this,"Select an assignment.");return;}if(JOptionPane.showConfirmDialog(this,"Delete this assignment?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)try{c.deleteAssignment(a.getId());load();changed.run();}catch(Exception ex){error(ex);}}
    private void load(){try{model.setRowCount(0);for(Assignment a:c.getAssignments())model.addRow(new Object[]{a.getId(),a.getSubjectId()==null?0:a.getSubjectId(),a.getTitle(),a.getDueDate(),a.getEstimatedHours(),a.getPriority(),a.isCompleted()?"Completed":"Pending"});}catch(Exception ex){error(ex);}}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Database error",JOptionPane.ERROR_MESSAGE);}
}
