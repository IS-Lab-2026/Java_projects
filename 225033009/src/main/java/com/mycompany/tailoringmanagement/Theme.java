package com.mycompany.tailoringmanagement;
import javax.swing.*;import javax.swing.plaf.*;import java.awt.*;
public class Theme  {
 public static void install() {try{for(var l:UIManager.getInstalledLookAndFeels())if(l.getName().equals("Nimbus")){UIManager.setLookAndFeel(l.getClassName());break;}}catch(Exception ignored){} UIManager.put("defaultFont",new FontUIResource("SansSerif",Font.PLAIN,14)); UIManager.put("nimbusBase",new Color(35,67,88));UIManager.put("control",new Color(240,245,248));}
 static void apply(JFrame f){walk(f.getContentPane()); f.setMinimumSize(f.getPreferredSize());}
 static void walk(Container c){for(Component x:c.getComponents()){if(x instanceof JLabel l && l.getText()!=null && l.getText().contains("Management")){l.setFont(l.getFont().deriveFont(Font.BOLD,17f));l.setForeground(new Color(25,58,79));} if(x instanceof JTable t){t.setRowHeight(28);t.setFillsViewportHeight(true);t.getTableHeader().setReorderingAllowed(false);} if(x instanceof Container a)walk(a);}}
}
