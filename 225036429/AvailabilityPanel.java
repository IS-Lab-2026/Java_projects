package com.studymate.view;

import com.studymate.controller.StudyMateController;
import com.studymate.model.Availability;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AvailabilityPanel extends JPanel {
    private final StudyMateController c;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Label","Date","Start","End","Type","Notes"},0){public boolean isCellEditable(int r,int col){return false;}};
    private final JTable table=new JTable(model);
    public AvailabilityPanel(StudyMateController c){this.c=c;setLayout(new BorderLayout(10,10));setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel h=new JLabel("Availability and commitments");h.setFont(new Font("SansSerif",Font.BOLD,20));add(h,BorderLayout.NORTH);table.setRowHeight(26);add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel b=new JPanel(new FlowLayout(FlowLayout.LEFT));JButton add=new JButton("Add time block"),del=new JButton("Delete selected"),refresh=new JButton("Refresh");
        add.addActionListener(e->add());del.addActionListener(e->delete());refresh.addActionListener(e->load());b.add(add);b.add(del);b.add(refresh);add(b,BorderLayout.SOUTH);load();}
    private void add(){JTextField label=new JTextField(),date=new JTextField(java.time.LocalDate.now().toString()),start=new JTextField("17:00"),end=new JTextField("19:00"),notes=new JTextField();
        JComboBox<String> kind=new JComboBox<>(new String[]{"AVAILABLE","BUSY"});JPanel p=new JPanel(new GridLayout(0,2,8,8));
        p.add(new JLabel("Label"));p.add(label);p.add(new JLabel("Date (YYYY-MM-DD)"));p.add(date);p.add(new JLabel("Start (HH:MM)"));p.add(start);p.add(new JLabel("End (HH:MM)"));p.add(end);p.add(new JLabel("Type"));p.add(kind);p.add(new JLabel("Notes"));p.add(notes);
        if(JOptionPane.showConfirmDialog(this,p,"Add availability / commitment",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{java.time.LocalDate.parse(date.getText().trim());java.time.LocalTime a=java.time.LocalTime.parse(start.getText().trim()),z=java.time.LocalTime.parse(end.getText().trim());if(!z.isAfter(a))throw new IllegalArgumentException("End time must be after start time.");
            c.addAvailability(new Availability(label.getText().isBlank()?"Time block":label.getText().trim(),date.getText().trim(),a.toString(),z.toString(),(String)kind.getSelectedItem(),notes.getText().trim()));load();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Use YYYY-MM-DD and HH:MM formats. "+ex.getMessage(),"Invalid time block",JOptionPane.WARNING_MESSAGE);}}
    private void delete(){int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a time block.");return;}try{c.deleteAvailability((int)model.getValueAt(r,0));load();}catch(Exception ex){error(ex);}}
    private void load(){try{model.setRowCount(0);for(Availability a:c.getAvailability())model.addRow(new Object[]{a.getId(),a.getLabel(),a.getDate(),a.getStartTime(),a.getEndTime(),a.getKind(),a.getNotes()});}catch(Exception ex){error(ex);}}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Database error",JOptionPane.ERROR_MESSAGE);}
}
