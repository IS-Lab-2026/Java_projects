package beyond;

import static beyond.DatabaseConnection.*;
import javax.swing.table.DefaultTableModel;

class Request {
    static final String[] EDUCATION={"Registration Fees","School Materials","Hostel Fees","Mentorship"};
    static final String[] JUSTICE={"Legal Aid","Medical Assistance","Protection Assistance"};
    static final String[] STATES={"Pending","Approved","Completed","Rejected"};

    static DefaultTableModel mine(User u) throws Exception {
        return query("SELECT request_id ID,category Category,assistance Assistance,status Status FROM requests WHERE user_id=? ORDER BY request_id DESC",u.id());
    }
    static DefaultTableModel details(User u,int id) throws Exception {
        var m=query("SELECT category,assistance,district,amount,description,status,COALESCE(admin_comment,''),request_date FROM requests WHERE request_id=? AND user_id=?",id,u.id());
        if(m.getRowCount()==0) throw new Exception("Request unavailable.");
        return m;
    }
    static void save(User u,int id,String category,String assistance,String district,Object amount,String description) throws Exception {
        if(id==0)
            update("INSERT INTO requests(category,assistance,district,amount,description,user_id,request_date) VALUES(?,?,?,?,?,?,CURDATE())",
                    category,assistance,district,amount,description,u.id());
        else
            update("UPDATE requests SET category=?,assistance=?,district=?,amount=?,description=?,sponsor_id=NULL,admin_comment=NULL WHERE user_id=? AND request_id=? AND status='Pending'",
                    category,assistance,district,amount,description,u.id(),id);
    }
    static void delete(User u,int id) throws Exception {
        update("DELETE FROM requests WHERE user_id=? AND request_id=? AND status='Pending'",u.id(),id);
    }
}
