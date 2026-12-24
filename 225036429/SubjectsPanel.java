package com.studymate.view;

import com.studymate.controller.StudyMateController;
import com.studymate.model.Subject;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SubjectsPanel extends JPanel {
    private final StudyMateController c; private final Runnable changed;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Subject","Code","Lecturer","Color"},0){public boolean isCellEditable(int r,int col){return false;}};
    private final JTable table=new JTable(model);
    public SubjectsPanel(StudyMateController c,Runnable changed){this.c=c;this.changed=changed;setLayout(new BorderLayout(10,10));setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel h=new JLabel("Subject management");h.setFont(new Font("SansSerif",Font.BOLD,20));add(h,BorderLayout.NORTH);
        table.setRowHeight(26);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton add=new JButton("Add subject"),edit=new JButton("Edit selected"),del=new JButton("Delete selected"),refresh=new JButton("Refresh");
        add.addActionListener(e->edit(null));edit.addActionListener(e->edit(selected()));del.addActionListener(e->delete());refresh.addActionListener(e->load());
        buttons.add(add);buttons.add(edit);buttons.add(del);buttons.add(refresh);add(buttons,BorderLayout.SOUTH);load();}
    private Subject selected(){int r=table.getSelectedRow();if(r<0)return null;return new Subject((int)model.getValueAt(r,0),(String)model.getValueAt(r,1),(String)model.getValueAt(r,2),(String)model.getValueAt(r,3),(String)model.getValueAt(r,4));}
    private void edit(Subject old){JTextField name=new JTextField(old==null?"":old.getName()),code=new JTextField(old==null?"":old.getCode()),lecturer=new JTextField(old==null?"":old.getLecturer()),color=new JTextField(old==null?"":old.getColor());
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Subject name *"));p.add(name);p.add(new JLabel("Course code"));p.add(code);p.add(new JLabel("Lecturer"));p.add(lecturer);p.add(new JLabel("Color / label"));p.add(color);
        if(JOptionPane.showConfirmDialog(this,p,old==null?"Add subject":"Edit subject",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(name.getText().isBlank()){JOptionPane.showMessageDialog(this,"Subject name is required.");return;}
        try{c.saveSubject(old==null?new Subject(name.getText().trim(),code.getText().trim(),lecturer.getText().trim(),color.getText().trim()):new Subject(old.getId(),name.getText().trim(),code.getText().trim(),lecturer.getText().trim(),color.getText().trim()));load();changed.run();}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Save error",JOptionPane.ERROR_MESSAGE);}}
    private void delete(){Subject s=selected();if(s==null){JOptionPane.showMessageDialog(this,"Select a subject first.");return;}if(JOptionPane.showConfirmDialog(this,"Delete "+s.getName()+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)try{c.deleteSubject(s.getId());load();changed.run();}catch(Exception ex){error(ex);}}
    private void load(){try{model.setRowCount(0);for(Subject s:c.getSubjects())model.addRow(new Object[]{s.getId(),s.getName(),s.getCode(),s.getLecturer(),s.getColor()});}catch(Exception ex){error(ex);}}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Database error",JOptionPane.ERROR_MESSAGE);}
}
