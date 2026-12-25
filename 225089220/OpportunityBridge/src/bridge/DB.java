package bridge;

import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class DB {
    private static String url, user, password;
    static final String[] categories={"Scholarship","Internship","Job","Volunteer","Professional development","Competition","Technology","Leadership","Research","Free course","English","Computer skills","Application preparation"};
    static Connection connect() throws SQLException {
        return DriverManager.getConnection(url,user,password);
    }
    static void setup() throws Exception {
        Properties p=new Properties();
        Path file=Path.of("database.properties");
        if(Files.exists(file)) try(var in=Files.newInputStream(file)){p.load(in);}
        String name=p.getProperty("database","OpportunityBridge_DB");
        if(!name.matches("[a-zA-Z0-9_]+")) throw new Exception("Invalid database name");
        user=p.getProperty("user","root");
        password=p.getProperty("password","");
        String base="jdbc:mariadb://127.0.0.1:"+Integer.parseInt(p.getProperty("port","3306"))+"/";
        String options="?sslMode=disable&connectTimeout=3000";
        url=base+name+options;
        try(Connection c=DriverManager.getConnection(base+options,user,password); Statement s=c.createStatement()){
            s.execute("CREATE DATABASE IF NOT EXISTS "+name+" CHARACTER SET utf8mb4");
            s.execute("USE "+name);
            s.execute("CREATE TABLE IF NOT EXISTS users(id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(120),email VARCHAR(180) UNIQUE NOT NULL,secret VARCHAR(200),role VARCHAR(15),active BOOLEAN DEFAULT TRUE)");
            s.execute("CREATE TABLE IF NOT EXISTS opportunities(id INT AUTO_INCREMENT PRIMARY KEY,title VARCHAR(160),category VARCHAR(60),funding VARCHAR(100),level VARCHAR(100),location VARCHAR(120),deadline DATE,eligibility TEXT,steps TEXT,link VARCHAR(500),status VARCHAR(20))");
            s.execute("CREATE TABLE IF NOT EXISTS saved(uid INT,oid INT,PRIMARY KEY(uid,oid),FOREIGN KEY(uid) REFERENCES users(id),FOREIGN KEY(oid) REFERENCES opportunities(id))");
            s.execute("CREATE TABLE IF NOT EXISTS setup_flags(flag VARCHAR(30) PRIMARY KEY)");
            c.setAutoCommit(false);
            if(update(c,"INSERT IGNORE INTO setup_flags VALUES('examples')")==1){
                update(c,"INSERT INTO users(full_name,email,secret,role) VALUES(?,?,?,?)","Administrator","admin@example.com",hash("Admin@2027"),"Admin");
                update(c,"INSERT INTO users(full_name,email,secret,role) VALUES(?,?,?,?)","Aline","student@example.com",hash("Student@2027"),"Student");
                sample(c,"Future Scholars Award","Scholarship","Fully funded","Undergraduate","2027-03-15","Open to secondary school graduates in Rwanda.","Prepare your transcript and motivation letter.");
                sample(c,"IT Support Intern","Internship","Paid","University","2027-06-30","IT students with basic computer skills.","Prepare a CV and a copy of your student ID.");
                sample(c,"Youth Innovation Challenge","Competition","Prize","All levels","2027-05-20","Young innovators in Rwanda.","Write a one-page project proposal.");
                sample(c,"English for Beginners","Free course","Free","Beginner",null,"All learners.","Practice introducing yourself and describing your studies.");
                sample(c,"CV and motivation letter guide","Application preparation","Free","All levels",null,"All learners.","CV: include contact details, education, skills and projects. Give a concrete result for each project. Motivation letter: explain your goal, why this programme fits and what you will contribute.");
                sample(c,"Java basics","Computer skills","Free","Beginner",null,"All learners.","Create a Java project in NetBeans. Print your name using System.out.println and run with F6.");
            }
            c.commit();
        }
    }
    static void sample(Connection c,String t,String cat,String f,String l,String d,String e,String steps)throws Exception {
        update(c,"INSERT INTO opportunities VALUES(NULL,?,?,?,?,?,?,?,?,?,?)",t,cat,f,l,"Rwanda",d,e,"Sample listing. "+steps,"","Published");
    }
    static PreparedStatement prepare(Connection c,String sql,Object... args)throws SQLException{
        PreparedStatement p=c.prepareStatement(sql);
        for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
        return p;
    }
    static int update(Connection c,String sql,Object... args)throws SQLException{
        try(var p=prepare(c,sql,args)){return p.executeUpdate();}
    }
    static int exec(String sql,Object... args)throws SQLException{
        try(var c=connect()){return update(c,sql,args);}
    }
    static List<String[]> rows(String sql,Object... args)throws SQLException{
        List<String[]> result=new ArrayList<>();
        try(var c=connect();var p=prepare(c,sql,args);var r=p.executeQuery()){
            while(r.next()){
                String[] row=new String[r.getMetaData().getColumnCount()];
                for(int i=0;i<row.length;i++)row[i]=Objects.toString(r.getString(i+1),"");
                result.add(row);
            }
        }
        return result;
    }
    static String derive(String pass,byte[] salt)throws Exception{
        var key=new PBEKeySpec(pass.toCharArray(),salt,600000,256);
        return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded());
    }
    static String hash(String pass)throws Exception{
        if(pass.isBlank()||pass.length()<8)throw new Exception("Use at least 8 characters for the password.");
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt)+":"+derive(pass,salt);
    }
    static String login(String email,String pass,String role)throws Exception{
        var list=rows("SELECT id,secret FROM users WHERE email=? AND role=? AND active=1",email,role);
        if(!list.isEmpty()){
            String[] row=list.get(0), parts=row[1].split(":");
            if(MessageDigest.isEqual(parts[1].getBytes(),derive(pass,Base64.getDecoder().decode(parts[0])).getBytes()))return row[0];
        }
        throw new Exception("Check your role, email and password or ask the admin to verify your account.");
    }
}
