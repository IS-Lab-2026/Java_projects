package beyond;

import static beyond.DatabaseConnection.*;
import javax.swing.table.DefaultTableModel;

record Sponsor(Integer id,String name) {
    public String toString(){ return id==null ? name : name+" (#"+id+")"; }
    static DefaultTableModel list(String search) throws Exception {
        String term="%"+search+"%";
        return query("SELECT sponsor_id ID,full_name Name,support_type AS `Support Type`,amount AS `Amount (RWF)`,phone Phone FROM sponsors WHERE full_name LIKE ? OR support_type LIKE ? OR phone LIKE ? ORDER BY sponsor_id DESC",term,term,term);
    }
    static void save(int id,String name,String phone,String type,Object amount) throws Exception {
        if(id==0) update("INSERT INTO sponsors(full_name,phone,support_type,amount) VALUES(?,?,?,?)",name,phone,type,amount);
        else update("UPDATE sponsors SET full_name=?,phone=?,support_type=?,amount=? WHERE sponsor_id=?",name,phone,type,amount,id);
    }
    static void delete(int id) throws Exception {
        update("DELETE FROM sponsors WHERE sponsor_id=?",id);
    }
}
