package InternConnect;

/* =========================================================
   InternConnect - Internship Based Job Portal (SINGLE FILE)
   File: InternConnect.java
   Tech: Java + Java Swing + MySQL + JDBC
   ---------------------------------------------------------
   DEMO LOGINS:
   Admin   : admin@gmail.com / admin123   (Register code: ADMIN-2026)
   Company : hr@technova.com / 1234
   Student : ashraful04@gmail.com / 1234
   ========================================================= */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URI;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.List;

public final class InternConnect extends JFrame {

    /* ============ LIGHT THEME ============ */
    static final Color APPBG=new Color(238,242,247);
    static final Color CARD=Color.WHITE;
    static final Color LBLUE=new Color(37,99,235);
    static final Color LBLUEBG=new Color(219,234,254);
    static final Color LTXT=new Color(30,41,59);
    static final Color LMUT=new Color(100,116,139);
    static final Color LLNE=new Color(226,232,240);
    static final Color RED=new Color(220,38,38);
    static final Color GREEN=new Color(22,163,74);
    static final Color ORNG=new Color(217,119,6);

    static final Font F_H1=new Font("Segoe UI",Font.BOLD,22);
    static final Font F_H2=new Font("Segoe UI",Font.BOLD,15);
    static final Font F_H3=new Font("Segoe UI",Font.BOLD,13);
    static final Font F_BODY=new Font("Segoe UI",Font.PLAIN,13);
    static final Font F_SMALL=new Font("Segoe UI",Font.PLAIN,11);
    static final Font F_TITLE=new Font("Segoe UI",Font.BOLD,40);

    static final String ADMIN_CODE="ADMIN-2026";

    static final String[] UNIS={"Jagannath University","University of Dhaka","BUET","DUET","KUET",
        "RUET","CUET","Chittagong University","Rajshahi University","Jahangirnagar University",
        "SUST","Islamic University","UIU","BRAC University","NSU","EWU","AUST",
        "Daffodil University","Green University","IUT"};
    static final String[] DEPTS={"CSE","EEE","ECE","BME","IT","ICE","Civil","Mechanical",
        "Physics","Mathematics","IIT"};
    static final String[] DEPTS_JOB={"CSE","EEE","ECE","BME","IT","Others"};
    static final String[] COUNTRIES={"Bangladesh","India","Pakistan","Sri Lanka","Nepal","USA","Other"};
    static final String[] DURATIONS={"3 Months (Summer Internship)","6 Months (1 Full Semester)",
        "Full Semester (per university calendar)","1 Year"};
    static final String[] SCHEDULES={"Full-time (9AM-5PM, weekdays)",
        "Part-time (evenings/weekends, alongside classes)","Flexible / Remote schedule"};
    static final String[] YEARS={"1st Year","2nd Year","3rd Year","4th Year","5th Year"};
    static final String[] SEMS={"1st Semester","2nd Semester","3rd Semester","4th Semester",
        "5th Semester","6th Semester","7th Semester","8th Semester"};

    /* ================= DATA MODEL ================= */
    static class IcUser {
        int id; String name,email,password,role;
        String university="",dept="",cgpa="",skills="",github="",phone="";
        String industry="",location="",photoPath="",desig="";
        String country="",studentId="",sess="",currentYear="",currentSemester="";
        String expectedGrad="",degreeSummary="",hsc="",ssc="";
        String portfolio="",resumeUrl="",idCardPath="";
        String linkedin="",cvPath="";
        List<String> certificates=new ArrayList<>();
        IcUser(int id,String name,String email,String password,String role){
            this.id=id;this.name=name;this.email=email;this.password=password;this.role=role;
        }
    }
    static class IcJob {
        int id,companyId; String title,type,paid,location,salary,skills,deadline,description,dept;
        String duration="",schedule="";
    }
    static class IcApp {
        int id,studentId,jobId; String status="",date="",offer="",offerDate="",offerTime="";
    }
    static class IcRep {
        int id,companyId,tech,comm,team,overall;
        String dept="",intern="",comments="",date="";
    }
    static class IcNotif {
        int id,userId; String title="",msg="",date=""; Color c=LBLUE;
    }

    static final List<IcUser> users=new ArrayList<>();
    static final List<IcJob> jobs=new ArrayList<>();
    static final List<IcApp> apps=new ArrayList<>();
    static final List<IcRep> reps=new ArrayList<>();
    static final List<IcNotif> notifs=new ArrayList<>();
    static IcUser session;
    static String authRole="STUDENT";
    static String lastRegisteredEmail="",lastRegisteredPass="",lastRegisteredRole="";
    static int seqUser=1,seqJob=1,seqApp=1,seqRep=1,seqNotif=1;

    /* ================= MYSQL DATABASE (JDBC) ================= */
    static Connection con;
    static final String DB_NAME="internconnect_db";
    static final String DB_USER="root";
    static final String DB_PASS="";

    static void dbConnect() throws Exception {
        try{ Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch(ClassNotFoundException e1){ Class.forName("com.mysql.jdbc.Driver"); }
        String base="jdbc:mysql://localhost:3306/";
        String opt="?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        Connection tmp=DriverManager.getConnection(base+opt,DB_USER,DB_PASS);
        tmp.createStatement().executeUpdate("CREATE DATABASE IF NOT EXISTS "+DB_NAME);
        tmp.close();
        con=DriverManager.getConnection(base+DB_NAME+opt,DB_USER,DB_PASS);
        Statement st=con.createStatement();
        st.executeUpdate("CREATE TABLE IF NOT EXISTS users("
            +"id INT PRIMARY KEY,"
            +"name VARCHAR(120),email VARCHAR(140),password VARCHAR(140),role VARCHAR(20),"
            +"university VARCHAR(160) DEFAULT '',dept VARCHAR(60) DEFAULT '',cgpa VARCHAR(20) DEFAULT '',"
            +"skills TEXT,github VARCHAR(250) DEFAULT '',phone VARCHAR(40) DEFAULT '',"
            +"industry VARCHAR(140) DEFAULT '',location VARCHAR(140) DEFAULT '',"
            +"photoPath VARCHAR(450) DEFAULT '',desig VARCHAR(140) DEFAULT '',"
            +"country VARCHAR(60) DEFAULT '',studentId VARCHAR(60) DEFAULT '',"
            +"sess VARCHAR(60) DEFAULT '',currentYear VARCHAR(60) DEFAULT '',"
            +"currentSemester VARCHAR(60) DEFAULT '',expectedGrad VARCHAR(60) DEFAULT '',"
            +"degreeSummary VARCHAR(450) DEFAULT '',hsc VARCHAR(450) DEFAULT '',ssc VARCHAR(450) DEFAULT '',"
            +"portfolio VARCHAR(280) DEFAULT '',resumeUrl VARCHAR(450) DEFAULT '',"
            +"idCardPath VARCHAR(450) DEFAULT '',cvPath VARCHAR(450) DEFAULT '',"
            +"linkedin VARCHAR(280) DEFAULT '',certificates TEXT)");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS jobs("
            +"id INT PRIMARY KEY,companyId INT,title VARCHAR(180),type VARCHAR(30),"
            +"paid VARCHAR(20),location VARCHAR(140),salary VARCHAR(60),skills VARCHAR(450),"
            +"deadline VARCHAR(30),description TEXT,dept VARCHAR(60),"
            +"duration VARCHAR(140),schedule VARCHAR(190))");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS applications("
            +"id INT PRIMARY KEY,studentId INT,jobId INT,status VARCHAR(30),"
            +"appDate VARCHAR(30),offer VARCHAR(30) DEFAULT '',"
            +"offerDate VARCHAR(30) DEFAULT '',offerTime VARCHAR(30) DEFAULT '')");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS reports("
            +"id INT PRIMARY KEY,companyId INT DEFAULT 0,dept VARCHAR(60),intern VARCHAR(140),"
            +"tech INT,comm INT,team INT,overall INT,comments TEXT,repDate VARCHAR(30))");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS notifications("
            +"id INT PRIMARY KEY,userId INT,title VARCHAR(180),msg TEXT,"
            +"notifDate VARCHAR(30),color VARCHAR(20))");
        st.close();
    }

    static void exec(String sql,Object... p){
        if(con==null) return;
        try{
            PreparedStatement ps=con.prepareStatement(sql);
            for(int i=0;i<p.length;i++) ps.setObject(i+1,p[i]);
            ps.executeUpdate(); ps.close();
        }catch(Exception e){ System.out.println("SQL ERROR: "+e.getMessage()); }
    }
    static String rs(ResultSet r,String c){
        try{ String v=r.getString(c); return v==null?"":v; }catch(Exception e){ return ""; }
    }

    static String joinCerts(IcUser u){ return String.join("\n",u.certificates); }
    static Color colorOfName(String s){
        if(s.equals("GREEN")) return GREEN;
        if(s.equals("ORNG")) return ORNG;
        if(s.equals("RED")) return RED;
        return LBLUE;
    }
    static String nameOfColor(Color c){
        if(c.equals(GREEN)) return "GREEN";
        if(c.equals(ORNG)) return "ORNG";
        if(c.equals(RED)) return "RED";
        return "CYAN";
    }

    static void dbInsertUser(IcUser u){
        exec("INSERT INTO users VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
            u.id,u.name,u.email,u.password,u.role,u.university,u.dept,u.cgpa,u.skills,u.github,
            u.phone,u.industry,u.location,u.photoPath,u.desig,u.country,u.studentId,u.sess,
            u.currentYear,u.currentSemester,u.expectedGrad,u.degreeSummary,u.hsc,u.ssc,
            u.portfolio,u.resumeUrl,u.idCardPath,u.cvPath,u.linkedin,joinCerts(u));
    }
    static void dbUpdateUser(IcUser u){
        exec("UPDATE users SET name=?,email=?,password=?,role=?,university=?,dept=?,cgpa=?,skills=?,"
            +"github=?,phone=?,industry=?,location=?,photoPath=?,desig=?,country=?,studentId=?,sess=?,"
            +"currentYear=?,currentSemester=?,expectedGrad=?,degreeSummary=?,hsc=?,ssc=?,portfolio=?,"
            +"resumeUrl=?,idCardPath=?,cvPath=?,linkedin=?,certificates=? WHERE id=?",
            u.name,u.email,u.password,u.role,u.university,u.dept,u.cgpa,u.skills,u.github,u.phone,
            u.industry,u.location,u.photoPath,u.desig,u.country,u.studentId,u.sess,u.currentYear,
            u.currentSemester,u.expectedGrad,u.degreeSummary,u.hsc,u.ssc,u.portfolio,u.resumeUrl,
            u.idCardPath,u.cvPath,u.linkedin,joinCerts(u),u.id);
    }
    static void dbDeleteUser(int id){
        exec("DELETE FROM users WHERE id=?",id);
        exec("DELETE FROM applications WHERE studentId=?",id);
        exec("DELETE FROM jobs WHERE companyId=?",id);
        exec("DELETE FROM notifications WHERE userId=?",id);
        exec("DELETE FROM reports WHERE companyId=?",id);
    }
    static void dbInsertJob(IcJob j){
        exec("INSERT INTO jobs VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",
            j.id,j.companyId,j.title,j.type,j.paid,j.location,j.salary,j.skills,
            j.deadline,j.description,j.dept,j.duration,j.schedule);
    }
    static void dbDeleteJob(int id){
        exec("DELETE FROM jobs WHERE id=?",id);
        exec("DELETE FROM applications WHERE jobId=?",id);
    }
    static void dbInsertApp(IcApp a){
        exec("INSERT INTO applications VALUES(?,?,?,?,?,?,?,?)",
            a.id,a.studentId,a.jobId,a.status,a.date,a.offer,a.offerDate,a.offerTime);
    }
    static void dbUpdateApp(IcApp a){
        exec("UPDATE applications SET status=?,offer=?,offerDate=?,offerTime=? WHERE id=?",
            a.status,a.offer,a.offerDate,a.offerTime,a.id);
    }
    static void dbInsertReport(IcRep r){
        exec("INSERT INTO reports VALUES(?,?,?,?,?,?,?,?,?,?)",
            r.id,r.companyId,r.dept,r.intern,r.tech,r.comm,r.team,r.overall,r.comments,r.date);
    }
    static void dbDeleteReport(int id){ exec("DELETE FROM reports WHERE id=?",id); }
    static void dbClearNotifs(int uid){ exec("DELETE FROM notifications WHERE userId=?",uid); }

    static void dbLoad(){
        if(con==null) return;
        try{
            users.clear();
            ResultSet r=con.createStatement().executeQuery("SELECT * FROM users");
            while(r.next()){
                IcUser u=new IcUser(r.getInt("id"),rs(r,"name"),rs(r,"email"),rs(r,"password"),rs(r,"role"));
                u.university=rs(r,"university");u.dept=rs(r,"dept");u.cgpa=rs(r,"cgpa");
                u.skills=rs(r,"skills");u.github=rs(r,"github");u.phone=rs(r,"phone");
                u.industry=rs(r,"industry");u.location=rs(r,"location");u.photoPath=rs(r,"photoPath");
                u.desig=rs(r,"desig");u.country=rs(r,"country");u.studentId=rs(r,"studentId");
                u.sess=rs(r,"sess");u.currentYear=rs(r,"currentYear");u.currentSemester=rs(r,"currentSemester");
                u.expectedGrad=rs(r,"expectedGrad");u.degreeSummary=rs(r,"degreeSummary");
                u.hsc=rs(r,"hsc");u.ssc=rs(r,"ssc");u.portfolio=rs(r,"portfolio");
                u.resumeUrl=rs(r,"resumeUrl");u.idCardPath=rs(r,"idCardPath");u.cvPath=rs(r,"cvPath");
                u.linkedin=rs(r,"linkedin");
                String certs=rs(r,"certificates");
                if(!certs.trim().isEmpty())
                    for(String c:certs.split("\n")) if(!c.trim().isEmpty()) u.certificates.add(c.trim());
                users.add(u);
                if(u.id>=seqUser) seqUser=u.id+1;
            }
            r.close();
            jobs.clear();
            ResultSet rj=con.createStatement().executeQuery("SELECT * FROM jobs");
            while(rj.next()){
                IcJob j=new IcJob();
                j.id=rj.getInt("id");j.companyId=rj.getInt("companyId");
                j.title=rs(rj,"title");j.type=rs(rj,"type");j.paid=rs(rj,"paid");
                j.location=rs(rj,"location");j.salary=rs(rj,"salary");j.skills=rs(rj,"skills");
                j.deadline=rs(rj,"deadline");j.description=rs(rj,"description");j.dept=rs(rj,"dept");
                j.duration=rs(rj,"duration");j.schedule=rs(rj,"schedule");
                jobs.add(j);
                if(j.id>=seqJob) seqJob=j.id+1;
            }
            rj.close();
            apps.clear();
            ResultSet ra=con.createStatement().executeQuery("SELECT * FROM applications");
            while(ra.next()){
                IcApp a=new IcApp();
                a.id=ra.getInt("id");a.studentId=ra.getInt("studentId");a.jobId=ra.getInt("jobId");
                a.status=rs(ra,"status");a.date=rs(ra,"appDate");a.offer=rs(ra,"offer");
                a.offerDate=rs(ra,"offerDate");a.offerTime=rs(ra,"offerTime");
                apps.add(a);
                if(a.id>=seqApp) seqApp=a.id+1;
            }
            ra.close();
            reps.clear();
            ResultSet rr=con.createStatement().executeQuery("SELECT * FROM reports");
            while(rr.next()){
                IcRep x=new IcRep();
                x.id=rr.getInt("id");x.companyId=rr.getInt("companyId");x.dept=rs(rr,"dept");
                x.intern=rs(rr,"intern");x.tech=rr.getInt("tech");x.comm=rr.getInt("comm");
                x.team=rr.getInt("team");x.overall=rr.getInt("overall");
                x.comments=rs(rr,"comments");x.date=rs(rr,"repDate");
                reps.add(x);
                if(x.id>=seqRep) seqRep=x.id+1;
            }
            rr.close();
            notifs.clear();
            ResultSet rn=con.createStatement().executeQuery("SELECT * FROM notifications");
            while(rn.next()){
                IcNotif n=new IcNotif();
                n.id=rn.getInt("id");n.userId=rn.getInt("userId");n.title=rs(rn,"title");
                n.msg=rs(rn,"msg");n.date=rs(rn,"notifDate");n.c=colorOfName(rs(rn,"color"));
                notifs.add(n);
                if(n.id>=seqNotif) seqNotif=n.id+1;
            }
            rn.close();
        }catch(Exception e){ System.out.println("LOAD ERROR: "+e.getMessage()); }
    }
    static void persistAll(){
        for(IcUser u:users) dbInsertUser(u);
        for(IcJob j:jobs) dbInsertJob(j);
        for(IcApp a:apps) dbInsertApp(a);
        for(IcRep r:reps) dbInsertReport(r);
    }
    static void notify(int userId,String title,String msg,Color c){
        IcNotif n=new IcNotif();
        n.id=seqNotif++;n.userId=userId;n.title=title;n.msg=msg;n.date=today();n.c=c;
        notifs.add(n);
        exec("INSERT INTO notifications VALUES(?,?,?,?,?,?)",n.id,userId,title,msg,n.date,nameOfColor(c));
    }

    /* ================= SEED DATA ================= */
    static void seedData(){
        IcUser a=new IcUser(1,"System Admin","admin@gmail.com","admin123","ADMIN");
        a.desig="Super Admin";
        IcUser c1=new IcUser(2,"TechNova Ltd.","hr@technova.com","1234","COMPANY");
        c1.industry="Software House";c1.location="Dhaka";
        IcUser c2=new IcUser(3,"DataEdge","hr@dataedge.com","1234","COMPANY");
        c2.industry="Data & Analytics";c2.location="Chattogram";
        IcUser c3=new IcUser(4,"Web Solutions","hr@websol.com","1234","COMPANY");
        c3.industry="Web Agency";c3.location="Remote";
        IcUser s1=new IcUser(5,"Ashraful Rahman","ashraful04@gmail.com","1234","STUDENT");
        s1.country="Bangladesh";s1.university="Jahangirnagar University";s1.dept="IIT";
        s1.studentId="1838";s1.sess="2020-21";s1.cgpa="3.75";s1.phone="01676054098";
        s1.currentYear="3rd Year";s1.currentSemester="6th Semester";s1.expectedGrad="2026-08-31";
        s1.degreeSummary="B.Sc. (Hons) in Information Technology, Jahangirnagar University";
        s1.hsc="Hathazari College, Science, GPA 5.00, 2021";
        s1.ssc="Hathazari Govt. High School, Science, GPA 5.00, 2019";
        s1.skills="java, python, c++, html, css, javascript, mysql, git, problem solving";
        s1.github="github.com/ashraful";
        IcUser s2=new IcUser(6,"Nusrat Jahan","nusrat@ic.com","1234","STUDENT");
        s2.country="Bangladesh";s2.university="BUET";s2.dept="CSE";
        s2.studentId="1901042";s2.sess="2019-20";s2.cgpa="3.80";s2.phone="01812345678";
        s2.skills="html, css, javascript, react, git";s2.github="github.com/nusratj";
        IcUser s3=new IcUser(7,"Shaoriar","shaoriar@ic.com","1234","STUDENT");
        s3.country="Bangladesh";s3.university="Jahangirnagar University";s3.dept="IIT";
        s3.studentId="1838";s3.sess="2020-21";s3.cgpa="3.56";s3.phone="01912345678";
        s3.skills="python, sql, excel";
        IcUser s4=new IcUser(8,"Tania","tania@gmail.com","12341234","STUDENT");
        s4.country="Bangladesh";s4.university="Jahangirnagar University";s4.dept="IIT";
        s4.studentId="1838";s4.sess="2020-21";s4.cgpa="3.80";s4.phone="01547882262";
        s4.skills="python, sql, excel";
        users.add(a);users.add(c1);users.add(c2);users.add(c3);
        users.add(s1);users.add(s2);users.add(s3);users.add(s4);
        seqUser=9;

        jobs.add(job(1,2,"Java Developer Intern","Internship","Paid","Hybrid","12,000 BDT",
            "java, oop, mysql, git","2026-03-20","CSE",
            "Work with our backend team on real products.",
            "6 Months (1 Full Semester)","Part-time (evenings/weekends, alongside classes)"));
        jobs.add(job(2,2,"Software Engineering Intern","Internship","Paid","On-site","10,000 BDT",
            "java, sql, git","2026-03-25","EEE",
            "Full software lifecycle exposure with mentorship.",
            "3 Months (Summer Internship)","Full-time (9AM-5PM, weekdays)"));
        jobs.add(job(3,3,"Data Analyst Intern","Internship","Unpaid","On-site","",
            "sql, excel, python","2026-03-15","CSE",
            "Prepare data reports and dashboards. Certificate provided.",
            "3 Months (Summer Internship)","Full-time (9AM-5PM, weekdays)"));
        jobs.add(job(4,3,"QA Testing Intern","Internship","Unpaid","Remote","",
            "testing, java","2026-03-30","ECE",
            "Write test cases and test desktop applications.",
            "3 Months (Summer Internship)","Flexible / Remote schedule"));
        jobs.add(job(5,3,"Database Administrator Intern","Internship","Paid","Chattogram","10,500 BDT",
            "sql, mysql, backup, tuning","2026-05-05","IT",
            "Assist in managing production databases and backups.",
            "3 Months (Summer Internship)","Part-time (evenings/weekends, alongside classes)"));
        jobs.add(job(6,4,"Web Development Intern","Internship","Paid","Remote","8,000 BDT",
            "html, css, javascript, react","2026-03-10","CSE",
            "Build responsive web pages with our design team.",
            "6 Months (1 Full Semester)","Flexible / Remote schedule"));
                /* ===== IT Related Jobs ===== */
        jobs.add(job(7,3,"Cybersecurity Intern","Internship","Unpaid","Remote","",
            "network security, linux, python, wireshark","2026-04-18","IT",
            "Assist the security team with vulnerability scans and log analysis. Certificate provided.",
            "6 Months (1 Full Semester)","Flexible / Remote schedule"));
        jobs.add(job(8,3,"IT Support Intern","Internship","Paid","Dhaka","9,000 BDT",
            "troubleshooting, windows, networking, hardware","2026-04-05","IT",
            "Provide technical support to clients, manage tickets and maintain office IT equipment.",
            "6 Months (1 Full Semester)","Full-time (9AM-5PM, weekdays)"));
        jobs.add(job(9,2,"Network Operations Intern","Internship","Paid","Hybrid","11,000 BDT",
            "networking, cisco, linux, monitoring","2026-04-12","IT",
            "Monitor enterprise networks, configure routers and assist the NOC team.",
            "Full Semester (per university calendar)","Part-time (evenings/weekends, alongside classes)"));
        jobs.add(job(10,2,"Cloud Services Intern","Internship","Paid","Dhaka","13,000 BDT",
            "aws, linux, virtualization, networking","2026-05-02","IT",
            "Learn cloud infrastructure hands-on with our senior engineers (AWS/Azure).",
            "Full Semester (per university calendar)","Full-time (9AM-5PM, weekdays)"));

        /* ===== Others Department Jobs (non-CS students) ===== */
        jobs.add(job(11,4,"Digital Marketing Intern","Internship","Unpaid","Remote","",
            "marketing, social media, content writing, seo","2026-04-20","Others",
            "Create social media content and run digital campaigns. Great for non-CS students.",
            "3 Months (Summer Internship)","Flexible / Remote schedule"));
        jobs.add(job(12,4,"Business Development Intern","Internship","Paid","Dhaka","8,500 BDT",
            "communication, excel, presentation, research","2026-04-25","Others",
            "Support the sales team with market research and client communication.",
            "3 Months (Summer Internship)","Part-time (evenings/weekends, alongside classes)"));
        jobs.add(job(13,3,"Graphic Design Intern","Internship","Unpaid","Remote","",
            "photoshop, illustrator, canva, creativity","2026-04-28","Others",
            "Design marketing materials, social media posts and product graphics.",
            "3 Months (Summer Internship)","Flexible / Remote schedule"));
        jobs.add(job(14,2,"HR Operations Intern","Internship","Paid","Hybrid","7,000 BDT",
            "communication, excel, documentation, teamwork","2026-05-10","Others",
            "Assist HR team with recruitment, onboarding and employee records.",
            "6 Months (1 Full Semester)","Part-time (evenings/weekends, alongside classes)"));
        seqJob=15;

        apps.add(app(1,5,2,"Shortlisted","2026-02-18"));
        apps.add(app(2,5,6,"Interview","2026-02-19"));
        IcApp a3=app(3,5,1,"Selected","2026-02-20");
        a3.offer="Offered";a3.offerDate="2026-03-05";a3.offerTime="10:30 AM";
        apps.add(a3);
        apps.add(app(4,8,3,"Applied","2026-02-21"));
        seqApp=5;

        reps.add(rep(1,2,"IIT","Ashraful Rahman",85,90,80,85,"Strong technical base, great communication.","2026-02-10"));
        reps.add(rep(2,2,"CSE","Nusrat Jahan",88,92,85,88,"Excellent frontend skills.","2026-02-12"));
        seqRep=3;

        for(IcUser u:users) if(u.role.equals("STUDENT"))
            notify(u.id,"Welcome to InternConnect!","Your student account is ready. Browse internships and apply!",LBLUE);
    }
    static IcJob job(int id,int cid,String t,String type,String paid,String loc,String sal,
                     String sk,String dl,String dept,String desc,String dur,String schd){
        IcJob j=new IcJob();
        j.id=id;j.companyId=cid;j.title=t;j.type=type;j.paid=paid;j.location=loc;j.salary=sal;
        j.skills=sk;j.deadline=dl;j.dept=dept;j.description=desc;j.duration=dur;j.schedule=schd;
        return j;
    }
    static IcApp app(int id,int sid,int jid,String st,String d){
        IcApp a=new IcApp();a.id=id;a.studentId=sid;a.jobId=jid;a.status=st;a.date=d;return a;
    }
    static IcRep rep(int id,int cid,String dept,String intern,int t,int c,int tm,int o,String cm,String d){
        IcRep r=new IcRep();
        r.id=id;r.companyId=cid;r.dept=dept;r.intern=intern;r.tech=t;r.comm=c;r.team=tm;
        r.overall=o;r.comments=cm;r.date=d;return r;
    }

    /* ================= LOOKUPS / LOGIC ================= */
    static IcUser userById(int id){ for(IcUser u:users) if(u.id==id) return u; return null; }
    static IcJob jobById(int id){ for(IcJob j:jobs) if(j.id==id) return j; return null; }
    static String companyOf(IcJob j){ IcUser u=userById(j.companyId); return u==null?"-":u.name; }
    static int countRole(String role){ int n=0; for(IcUser u:users) if(u.role.equals(role)) n++; return n; }
    static boolean appliedBefore(int sid,int jid){
        for(IcApp a:apps) if(a.studentId==sid&&a.jobId==jid) return true; return false;
    }
    static int studentStatus(int sid,String st){
        int n=0; for(IcApp a:apps) if(a.studentId==sid&&a.status.equals(st)) n++; return n;
    }
    static int myAppCount(int sid){ int n=0; for(IcApp a:apps) if(a.studentId==sid) n++; return n; }
    static int myOffers(int sid){
        int n=0; for(IcApp a:apps) if(a.studentId==sid&&a.offer.equals("Offered")) n++; return n;
    }
    static int appsToCompany(int cid){
        int n=0; for(IcApp a:apps){ IcJob j=jobById(a.jobId); if(j!=null&&j.companyId==cid) n++; } return n;
    }
    static int companyInReview(int cid){
        int n=0; for(IcApp a:apps){ IcJob j=jobById(a.jobId);
            if(j!=null&&j.companyId==cid&&(a.status.equals("Shortlisted")||a.status.equals("Interview"))) n++; }
        return n;
    }
    static int offersSent(int cid){
        int n=0; for(IcApp a:apps){ IcJob j=jobById(a.jobId);
            if(j!=null&&j.companyId==cid&&a.offer.equals("Offered")) n++; } return n;
    }
    static int companyPostCount(int cid){ int n=0; for(IcJob j:jobs) if(j.companyId==cid) n++; return n; }
    static int jobAppCount(int jid){ int n=0; for(IcApp a:apps) if(a.jobId==jid) n++; return n; }
    static int matchPct(IcJob j,IcUser s){
        String[] parts=j.skills.toLowerCase().split(",");
        if(parts.length==0||parts[0].trim().isEmpty()) return 0;
        String mine=s.skills==null?"":s.skills.toLowerCase();
        int m=0;
        for(String p:parts){ String t=p.trim(); if(!t.isEmpty()&&mine.contains(t)) m++; }
        return m*100/parts.length;
    }
    static int requiredMatch(IcJob j){ return j.paid.equals("Paid")?75:60; }

    /* Profile percent - dynamic (19 field + certificate bonus) */
    static int profilePct(IcUser u){
        if(u==null) return 0;
        if(!u.role.equals("STUDENT")) return 100;
        String[] f={
            u.university,u.dept,u.cgpa,u.skills,u.phone,
            u.studentId,u.sess,u.github,u.country,
            u.currentYear,u.currentSemester,u.expectedGrad,
            u.degreeSummary,u.hsc,u.ssc,u.resumeUrl,u.cvPath,
            u.linkedin,u.photoPath
        };
        int filled=0;
        for(String s:f) if(s!=null&&!s.trim().isEmpty()) filled++;
        int pct=filled*100/f.length;
        if(!u.certificates.isEmpty()) pct=Math.min(100,pct+10);
        return Math.min(100,pct);
    }

    static String initials(String n){
        StringBuilder sb=new StringBuilder();
        for(String w:n.trim().split(" ")) if(w.length()>0) sb.append(Character.toUpperCase(w.charAt(0)));
        return sb.length()>2?sb.substring(0,2):sb.toString();
    }
    static Color colorOf(int id){
        Color[] cs={LBLUE,RED,GREEN,ORNG,new Color(168,85,247),new Color(236,72,153),
            new Color(13,148,136),new Color(59,130,246)};
        return cs[Math.abs(id)%cs.length];
    }
    static Color statusColor(String s){
        if(s.equals("Selected")||s.equals("Offered")) return GREEN;
        if(s.equals("Interview")) return ORNG;
        if(s.equals("Shortlisted")) return LBLUE;
        if(s.equals("Rejected")) return RED;
        return new Color(13,148,136);
    }
    static Color fgOn(Color bg){
        int l=(bg.getRed()*299+bg.getGreen()*587+bg.getBlue()*114)/1000;
        return l>160?new Color(20,30,45):Color.WHITE;
    }
    static String today(){ return new SimpleDateFormat("yyyy-MM-dd").format(new Date()); }

    /* ================= UI HELPERS ================= */
    static JLabel txt(String s,Font f,Color c){ JLabel l=new JLabel(s);l.setFont(f);l.setForeground(c);return l; }
    static JPanel boxY(){
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setOpaque(false);return p;
    }
    static JPanel row2(JComponent a,JComponent b){
        JPanel p=new JPanel(new GridLayout(1,2,12,0));p.setOpaque(false);p.add(a);p.add(b);return p;
    }
    static JComponent fg(String label,JComponent c){
        JPanel p=boxY();
        JLabel l=txt(label,F_SMALL,LMUT);l.setAlignmentX(0f);
        c.setAlignmentX(0f);
        p.add(l);p.add(Box.createVerticalStrut(4));p.add(c);
        return p;
    }
    static void selectCombo(JComboBox<String> c,String v){
        if(v==null||v.isEmpty()) return;
        for(int i=0;i<c.getItemCount();i++)
            if(c.getItemAt(i).equalsIgnoreCase(v)){ c.setSelectedIndex(i);return; }
    }
    static void prefW(JComponent c,int w){
        c.setPreferredSize(new Dimension(w,c.getPreferredSize().height));
    }
        /* Form width cap - boro screen eo input field full-stretch hobe na */
    static JComponent capForm(JComponent c){
        c.setMaximumSize(new Dimension(820,Integer.MAX_VALUE));
        c.setAlignmentX(0f);
        JPanel wrap=new JPanel();
        wrap.setLayout(new BoxLayout(wrap,BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.add(c);
        wrap.add(Box.createVerticalGlue());
        return wrap;
    }
    static GridBagConstraints gbcRow(int y,int pad){
        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=y;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;
        g.insets=new Insets(0,0,pad,0);
        return g;
    }
    static JScrollPane wrapScroll(JComponent c){
        JScrollPane sp=new JScrollPane(c);
        sp.setBorder(null);sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    /* Rounded card */
    static class DCard extends JPanel {
        int r; Color bgc,lnc;
        DCard(LayoutManager lm,Color bgc,int r,Color lnc){
            super(lm);setOpaque(false);this.bgc=bgc;this.r=r;this.lnc=lnc;
        }
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgc);
            g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),r,r));
            if(lnc!=null){
                g2.setColor(lnc);
                g2.draw(new RoundRectangle2D.Double(0,0,getWidth()-1,getHeight()-1,r,r));
            }
            g2.dispose();
        }
    }
    static DCard card(LayoutManager lm){
        DCard p=new DCard(lm,CARD,12,LLNE);
        p.setBorder(new EmptyBorder(16,20,16,20));
        return p;
    }

    /* ================= BUTTONS ================= */
    static class DBtn extends JButton {
        final Color bg,fgc,lnc; final boolean outlined;
        DBtn(String t,Color bg,Color fgc,Color lnc,boolean outlined,Font f,int py,int px){
            super(t);this.bg=bg;this.fgc=fgc;this.lnc=lnc;this.outlined=outlined;
            setFont(f);setContentAreaFilled(false);setFocusPainted(false);setBorderPainted(false);
            setOpaque(false);setBorder(new EmptyBorder(py,px,py,px));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D rr=new RoundRectangle2D.Double(0,0,getWidth()-1,getHeight()-1,8,8);
            Color fill,text,bord;
            if(!isEnabled()){ fill=new Color(226,232,240);text=new Color(148,163,184);bord=null; }
            else if(outlined){
                boolean hov=getModel().isRollover();
                fill=hov?new Color(241,245,249):CARD;text=hov?LBLUE:fgc;bord=hov?LBLUE:lnc;
            } else {
                boolean hov=getModel().isRollover();
                fill=hov?bg.brighter():bg;text=fgc;bord=null;
            }
            g2.setColor(fill);g2.fill(rr);
            if(bord!=null){ g2.setColor(bord);g2.draw(rr); }
            FontMetrics fm=g2.getFontMetrics(getFont());
            int tx=(getWidth()-fm.stringWidth(getText()))/2;
            int ty=(getHeight()+fm.getAscent()-fm.getDescent())/2;
            g2.setColor(text);g2.drawString(getText(),tx,ty);
            g2.dispose();
        }
    }
    static JButton btn(String t,Color bg,Color fg){ return new DBtn(t,bg,fg,null,false,F_H3,10,22); }
    static JButton primaryBtn(String t){ return btn(t,LBLUE,Color.WHITE); }
    static JButton ghostBtn(String t){ return new DBtn(t,null,LTXT,LLNE,true,F_H3,9,16); }
    static JButton smallBtn(String t,Color bg){ return new DBtn(t,bg,fgOn(bg),null,false,F_SMALL,6,12); }
    JButton backBtn(){
        JButton b=new DBtn("<  Back",null,LMUT,LLNE,true,F_SMALL,6,14);
        b.addActionListener(e->goBack());
        return b;
    }

    /* ================= INPUTS ================= */
    static JTextField lField(){
        JTextField f=new JTextField();f.setFont(F_BODY);f.setForeground(LTXT);
        f.setBackground(CARD);f.setCaretColor(LTXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LLNE),new EmptyBorder(9,11,9,11)));
        return f;
    }
    static JPasswordField lPass(){
        JPasswordField f=new JPasswordField();f.setFont(F_BODY);f.setForeground(LTXT);
        f.setBackground(CARD);f.setCaretColor(LTXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LLNE),new EmptyBorder(9,11,9,11)));
        return f;
    }
    static JTextArea lArea(int r){
        JTextArea a=new JTextArea(r,20);a.setFont(F_BODY);a.setForeground(LTXT);
        a.setBackground(CARD);a.setCaretColor(LTXT);a.setLineWrap(true);a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LLNE),new EmptyBorder(8,10,8,10)));
        return a;
    }
    static JComboBox<String> lCombo(String[] it){
        JComboBox<String> c=new JComboBox<>(it);
        c.setFont(F_BODY);c.setBackground(CARD);c.setForeground(LTXT);
        return c;
    }
    static JSpinner lSpinner(int val){
        JSpinner sp=new JSpinner(new SpinnerNumberModel(val,0,100,1));
        sp.setFont(F_BODY);
        JSpinner.DefaultEditor ed=(JSpinner.DefaultEditor)sp.getEditor();
        ed.getTextField().setBackground(CARD);
        ed.getTextField().setForeground(LTXT);
        ed.getTextField().setCaretColor(LTXT);
        return sp;
    }
    static JProgressBar lProgress(int val){
        JProgressBar pb=new JProgressBar(0,100);
        pb.setValue(val);pb.setForeground(LBLUE);pb.setBackground(new Color(226,232,240));
        pb.setStringPainted(true);pb.setString(val+"%");pb.setBorderPainted(false);
        pb.setFont(F_SMALL);
        return pb;
    }
    static DefaultTableModel model(Object[] cols){
        return new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){ return false; } };
    }
    static JTable lTable(DefaultTableModel m){
        JTable t=new JTable(m);
        t.setRowHeight(30);t.setFont(F_BODY);t.setForeground(LTXT);
        t.setBackground(CARD);t.setGridColor(new Color(233,238,244));
        t.setSelectionBackground(LBLUEBG);t.setSelectionForeground(LBLUE);
        t.setFillsViewportHeight(true);t.setRowSelectionAllowed(true);
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tb,Object v,boolean sel,boolean fo,int r,int c){
                Component comp=super.getTableCellRendererComponent(tb,v,sel,fo,r,c);
                comp.setBackground(sel?LBLUEBG:CARD);
                comp.setForeground(sel?LBLUE:LTXT);
                return comp;
            }
        });
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tb,Object v,boolean sel,boolean fo,int r,int c){
                Component comp=super.getTableCellRendererComponent(tb,v,sel,fo,r,c);
                comp.setBackground(new Color(248,250,252));comp.setForeground(LMUT);
                comp.setFont(F_H3);
                if(comp instanceof JLabel) ((JLabel)comp).setHorizontalAlignment(SwingConstants.LEFT);
                return comp;
            }
        });
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /* ================= SMALL COMPONENTS ================= */
    static JComponent rAvatar(String name,int size,Color c){
        DCard p=new DCard(new GridBagLayout(),c,8,null){
            public Dimension getPreferredSize(){ return new Dimension(size,size); }
            public Dimension getMaximumSize(){ return new Dimension(size,size); }
            public Dimension getMinimumSize(){ return new Dimension(size,size); }
        };
        p.add(txt(initials(name),new Font("Segoe UI",Font.BOLD,Math.max(12,size/2-2)),fgOn(c)),new GridBagConstraints());
        return p;
    }
    static JComponent avatar(IcUser u,int size){
        JLabel l=new JLabel();
        l.setPreferredSize(new Dimension(size,size));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        if(u!=null&&u.photoPath!=null&&!u.photoPath.isEmpty()){
            try{
                ImageIcon ic=new ImageIcon(u.photoPath);
                Image im=ic.getImage().getScaledInstance(size,size,Image.SCALE_SMOOTH);
                l.setIcon(new ImageIcon(im));
                l.setBorder(BorderFactory.createLineBorder(LLNE));
                return l;
            }catch(Exception ex){}
        }
        Color bg=u!=null?colorOf(u.id):LMUT;
        l.setOpaque(true);l.setBackground(bg);
        l.setForeground(fgOn(bg));
        l.setFont(new Font("Segoe UI",Font.BOLD,Math.max(11,size/2)));
        l.setText(u!=null?initials(u.name):"?");
        l.setBorder(BorderFactory.createLineBorder(LLNE));
        return l;
    }
    static JComponent chip(String s,Color bg,Color fg){
        DCard p=new DCard(new FlowLayout(FlowLayout.CENTER,10,4),bg,10,null);
        p.add(txt(s,F_SMALL,fg));
        return p;
    }
    static JComponent softChip(String s){
        DCard p=new DCard(new FlowLayout(FlowLayout.CENTER,10,4),LBLUEBG,12,null);
        p.add(txt(s,F_SMALL,LBLUE));
        return p;
    }
    static JComponent stripeV(Color c){
        DCard p=new DCard(new GridBagLayout(),c,3,null){
            public Dimension getPreferredSize(){ return new Dimension(5,50); }
            public Dimension getMaximumSize(){ return new Dimension(5,50); }
            public Dimension getMinimumSize(){ return new Dimension(5,50); }
        };
        return p;
    }
    static JComponent bannerCard(String t,String s){
        DCard b=card(new BorderLayout(14,0));
        b.add(stripeV(LBLUE),BorderLayout.WEST);
        JPanel tp=boxY();
        tp.add(txt(t,F_H1,LTXT));
        tp.add(Box.createVerticalStrut(3));
        tp.add(txt(s,F_BODY,LMUT));
        b.add(tp,BorderLayout.CENTER);
        return b;
    }
    static JComponent kv(String k,String v){
        JPanel p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        JLabel kl=txt(k,F_SMALL,LMUT);kl.setPreferredSize(new Dimension(160,20));
        p.add(kl,BorderLayout.WEST);
        p.add(txt(v==null||v.isEmpty()?"-":v,F_BODY,LTXT),BorderLayout.CENTER);
        return p;
    }
    static JLabel secHead(String s){ return txt(s.toUpperCase(),F_H3,LBLUE); }

    /* File / link helpers */
    String pickFile(String desc,String... ext){
        JFileChooser ch=new JFileChooser();
        ch.setFileFilter(new FileNameExtensionFilter(desc,ext));
        int r=ch.showOpenDialog(this);
        return r==JFileChooser.APPROVE_OPTION?ch.getSelectedFile().getAbsolutePath():null;
    }
    static void browse(String url){
        if(url==null||url.trim().isEmpty()) return;
        if(!url.startsWith("http")) url="https://"+url;
        try{ Desktop.getDesktop().browse(new URI(url)); }
        catch(Exception ex){ JOptionPane.showMessageDialog(null,"Cannot open link:\n"+url); }
    }
    static void openFile(String path){
        if(path==null||path.trim().isEmpty()) return;
        try{ Desktop.getDesktop().open(new File(path)); }
        catch(Exception ex){ JOptionPane.showMessageDialog(null,"Cannot open file:\n"+path); }
    }

    void info(String m){ JOptionPane.showMessageDialog(this,m,"InternConnect",JOptionPane.INFORMATION_MESSAGE); }
    void err(String m){ JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }

    /* ================= NAVIGATION ================= */
    final JPanel pageHolder=new JPanel(new BorderLayout());
    final Deque<String> backStack=new ArrayDeque<>();
    String currentKey="welcome";

    void showPage(String key){ navigateTo(key,true); }
    void navigateTo(String key,boolean remember){
        if(remember&&!currentKey.equals(key)){
            if(backStack.size()>60) backStack.removeLast();
            backStack.push(currentKey);
        }
        currentKey=key;
        renderKey(key);
    }
    void goBack(){
        String prev=backStack.isEmpty()?(session!=null?"dash":"welcome"):backStack.pop();
        navigateTo(prev,false);
    }
    void renderKey(String key){
        JComponent p;
        if(key.equals("welcome")) p=pageWelcome();
        else if(key.equals("role")) p=pageRole();
        else if(key.equals("login")) p=pageLogin();
        else if(key.equals("register")) p=pageRegister();
        else if(session!=null) p=dashboardPage(key);
        else p=pageWelcome();
        pageHolder.removeAll();
        pageHolder.add(p,BorderLayout.CENTER);
        pageHolder.revalidate();pageHolder.repaint();
    }
    void doNav(String key){
        if(key.equals("logout")){
            int ok=JOptionPane.showConfirmDialog(this,"Are you sure you want to logout?","Logout",JOptionPane.YES_NO_OPTION);
            if(ok==JOptionPane.YES_OPTION){ session=null;backStack.clear();navigateTo("welcome",false); }
            return;
        }
        showPage(key);
    }
    String pageTitle(String key){
        String role=session.role.charAt(0)+session.role.substring(1).toLowerCase();
        if(key.equals("dash")) return role+" Dashboard";
        if(key.equals("profile")) return "My Profile";
        if(key.equals("pbuilder")) return "Profile Builder";
        if(key.equals("internships")) return "Available Internships";
        if(key.equals("myapps")) return "My Applications";
        if(key.equals("interviews")) return "Interviews & Offers";
        if(key.equals("notif")) return "Notifications";
        if(key.equals("postjob")) return "Post Internship";
        if(key.equals("companyapps")) return "Applications";
        if(key.equals("report")) return "Evaluation Report";
        if(key.equals("adminusers")) return "Manage Users";
        if(key.equals("adminjobs")) return "Manage Internships";
        if(key.equals("adminreports")) return "All Reports";
        return role+" Dashboard";
    }
    JComponent contentOf(String key){
        if(key.equals("profile")) return pageProfile();
        if(key.equals("pbuilder")) return pageProfileBuilder();
        if(key.equals("internships")) return pageInternships();
        if(key.equals("myapps")) return pageMyApps();
        if(key.equals("interviews")) return pageInterviews();
        if(key.equals("notif")) return pageNotifs();
        if(key.equals("postjob")) return pagePostJob();
        if(key.equals("companyapps")) return pageCompanyApps();
        if(key.equals("report")) return pageReport();
        if(key.equals("adminusers")) return pageAdminUsers();
        if(key.equals("adminjobs")) return pageAdminJobs();
        if(key.equals("adminreports")) return pageAdminReports();
        return pageHome();
    }
    JComponent dashboardPage(String key){
        JPanel root=new JPanel(new BorderLayout());
        root.setBackground(APPBG);
        root.add(sidebar(session,key),BorderLayout.WEST);
        JPanel center=new JPanel(new BorderLayout());
        center.setBackground(APPBG);
        JPanel strip=new JPanel(new FlowLayout(FlowLayout.LEFT,24,14));
        strip.setBackground(CARD);
        strip.setBorder(BorderFactory.createMatteBorder(0,0,1,0,LLNE));
        strip.add(txt(pageTitle(key),new Font("Segoe UI",Font.BOLD,18),LTXT));
        center.add(strip,BorderLayout.NORTH);
        center.add(wrapScroll(contentOf(key)),BorderLayout.CENTER);
        root.add(center,BorderLayout.CENTER);
        return root;
    }

    /* ================= SIDEBAR ================= */
    JComponent sidebar(IcUser u,String active){
        JPanel s=new JPanel();
        s.setLayout(new BoxLayout(s,BoxLayout.Y_AXIS));
        s.setBackground(CARD);
        s.setPreferredSize(new Dimension(230,100));
        s.setBorder(BorderFactory.createMatteBorder(0,0,0,1,LLNE));

        JPanel br=new JPanel(new FlowLayout(FlowLayout.LEFT,16,14));
        br.setOpaque(false);br.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));
        br.add(txt("InternConnect",new Font("Segoe UI",Font.BOLD,16),LBLUE));
        s.add(br);

        JPanel up=new JPanel(new BorderLayout(10,0));
        up.setOpaque(false);up.setBorder(new EmptyBorder(4,16,12,10));
        up.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));
        up.add(avatar(u,44),BorderLayout.WEST);
        JPanel nm=boxY();
        JLabel n1=txt(u.name,F_H3,LTXT);n1.setAlignmentX(0f);
        JLabel n2=txt(u.role.charAt(0)+u.role.substring(1).toLowerCase(),F_SMALL,LMUT);n2.setAlignmentX(0f);
        nm.add(n1);nm.add(n2);
        up.add(nm,BorderLayout.CENTER);
        s.add(up);

        JSeparator sep=new JSeparator();
        sep.setForeground(LLNE);sep.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        s.add(sep);
        s.add(Box.createVerticalStrut(6));

        String[][] items;
        if(u.role.equals("STUDENT"))
            items=new String[][]{{"Dashboard","dash"},{"My Profile","profile"},
                {"Profile Builder","pbuilder"},{"Available Internships","internships"},
                {"My Applications","myapps"},{"Interview","interviews"},{"Notifications","notif"}};
        else if(u.role.equals("COMPANY"))
            items=new String[][]{{"Dashboard","dash"},{"Post Internship","postjob"},
                {"Applications","companyapps"},{"Reports","report"},{"Notifications","notif"}};
        else
            items=new String[][]{{"Dashboard","dash"},{"Manage Users","adminusers"},
                {"Internships","adminjobs"},{"Reports","adminreports"}};

        for(String[] it:items)
            s.add(new SideItem(it[0],it[1],it[1].equals(active)));
        s.add(Box.createVerticalGlue());
        s.add(new SideItem("Logout","logout",false));
        s.add(Box.createVerticalStrut(10));
        return s;
    }
    class SideItem extends JButton {
        SideItem(String label,final String key,final boolean act){
            super(label);
            setContentAreaFilled(false);setFocusPainted(false);setBorderPainted(false);
            setOpaque(false);
            setForeground(act?LBLUE:new Color(71,85,105));
            setFont(act?new Font("Segoe UI",Font.BOLD,13):F_BODY);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
            setPreferredSize(new Dimension(230,38));
            setMinimumSize(new Dimension(230,38));
            setAlignmentX(0f);
            setBorder(new EmptyBorder(6,22,6,10));
            addActionListener(e->doNav(key));
        }
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            boolean act=getForeground().equals(LBLUE);
            if(act){
                g2.setColor(LBLUEBG);
                g2.fillRect(0,0,getWidth(),getHeight());
            } else if(getModel().isRollover()){
                g2.setColor(new Color(241,245,249));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ============================================================
       WELCOME PAGE (FIXED)
       - Nav upore
       - Title + GAP + 5 menu cards = FRAME ER EKDOM MAJKHANE
       - Footer (copyright + stats) = FRAME ER EKDOM NICH E FIXED
       ============================================================ */
    JComponent pageWelcome(){
        JPanel p=new JPanel(new BorderLayout());
        p.setBackground(APPBG);

        /* ---------- NORTH: navbar ---------- */
        JPanel nav=new JPanel(new BorderLayout());
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(14,30,10,30));
        nav.add(txt("InternConnect",new Font("Segoe UI",Font.BOLD,18),LBLUE),BorderLayout.WEST);
        JPanel nr=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,0));nr.setOpaque(false);
        JLabel ab=navLink("About"),ct=navLink("Contact");
        ab.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){
            info("InternConnect connects students, companies and admins\nwith a smart skill-matching engine."); } });
        ct.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){
            info("Contact: support@internconnect.com"); } });
        JButton lg=new DBtn("Login",null,LTXT,LLNE,true,F_SMALL,7,16);
        lg.addActionListener(e->{ authRole="STUDENT";showPage("role"); });
        JButton rg=primaryBtn("Register");
        rg.addActionListener(e->{ authRole="STUDENT";showPage("register"); });
        nr.add(ab);nr.add(ct);nr.add(lg);nr.add(rg);
        nav.add(nr,BorderLayout.EAST);
        p.add(nav,BorderLayout.NORTH);

        /* ---------- CENTER: (title + gap + cards) frame er majkhane ---------- */
        JPanel centerWrap=new JPanel(new GridBagLayout());
        centerWrap.setBackground(APPBG);

        JPanel content=boxY();
        content.setBorder(new EmptyBorder(8,20,8,20));

        JLabel wt=txt("Welcome to",new Font("Segoe UI",Font.ITALIC,14),LMUT);
        wt.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(wt);
        content.add(Box.createVerticalStrut(4));

        JLabel big=txt("INTERNCONNECT",F_TITLE,LBLUE);
        big.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(big);
        content.add(Box.createVerticalStrut(8));

        JLabel sub=txt("Internship & Job Management System",new Font("Segoe UI",Font.BOLD,14),LTXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tag=txt("Connecting Students, Companies and Opportunities",
            new Font("Segoe UI",Font.ITALIC,12),LMUT);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(sub);
        content.add(Box.createVerticalStrut(3));
        content.add(tag);

        /* GAP between "Welcome to..." block and menu cards */
        content.add(Box.createVerticalStrut(38));

        JComponent[] cards={
            menuCard("Student Sign In","Internships, applications, interviews and offers",
                ()->{ authRole="STUDENT";showPage("login"); }),
            menuCard("Company Sign In","Post paid/unpaid internships and manage applicants",
                ()->{ authRole="COMPANY";showPage("login"); }),
            menuCard("Admin Sign In","Monitor students, companies and job posts",
                ()->{ authRole="ADMIN";showPage("login"); }),
            menuCard("Student Registration","Country, university, department and academic info",
                ()->{ authRole="STUDENT";showPage("register"); }),
            menuCard("Company Registration","Register your company and start hiring",
                ()->{ authRole="COMPANY";showPage("register"); })
        };
        for(JComponent c:cards){
            content.add(c);
            content.add(Box.createVerticalStrut(12));
        }

        centerWrap.add(content,new GridBagConstraints());
        p.add(centerWrap,BorderLayout.CENTER);

        /* ---------- SOUTH: footer frame er ekdom niche fixed ---------- */
        JPanel foot=new JPanel(new GridBagLayout());
        foot.setBackground(APPBG);
        foot.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,LLNE),
            new EmptyBorder(10,20,16,20)));
        JPanel fc=boxY();
        JLabel f1=txt("(c) 2026 InternConnect  |  All Rights Reserved",F_SMALL,LMUT);
        f1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel f2=txt(countRole("STUDENT")+" Students  |  "+countRole("COMPANY")+" Companies  |  "
            +jobs.size()+" Internship Posts",F_SMALL,LBLUE);
        f2.setAlignmentX(Component.CENTER_ALIGNMENT);
        fc.add(f1);
        fc.add(Box.createVerticalStrut(4));
        fc.add(f2);
        foot.add(fc,new GridBagConstraints());
        p.add(foot,BorderLayout.SOUTH);

        return p;
    }
    JLabel navLink(String s){
        JLabel l=txt(s,F_BODY,LMUT);
        l.setCursor(new Cursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ l.setForeground(LBLUE); }
            public void mouseExited(MouseEvent e){ l.setForeground(LMUT); }
        });
        return l;
    }
    JComponent menuCard(String title,String sub,final Runnable act){
        final DCard p=new DCard(new BorderLayout(14,0),CARD,10,null);
        p.setBorder(new EmptyBorder(12,18,12,18));
        p.setPreferredSize(new Dimension(640,62));
        p.setMaximumSize(new Dimension(640,62));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel mid=boxY();
        mid.add(txt(title,F_H2,LTXT));
        mid.add(txt(sub,F_SMALL,LMUT));
        p.add(mid,BorderLayout.CENTER);
        p.add(txt(">",new Font("Segoe UI",Font.BOLD,16),LMUT),BorderLayout.EAST);
        p.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ p.lnc=LBLUE;p.repaint(); }
            public void mouseExited(MouseEvent e){ p.lnc=null;p.repaint(); }
            public void mouseClicked(MouseEvent e){ act.run(); }
        });
        return p;
    }

    /* ================= ROLE SELECTION ================= */
    JComponent pageRole(){
        JPanel root=new JPanel(new GridBagLayout());
        root.setBackground(APPBG);
        DCard card=card(new GridBagLayout());
        card.setBorder(new EmptyBorder(24,32,24,32));
        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=0;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;

        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.add(backBtn(),BorderLayout.WEST);
        card.add(top,g);

        g.gridy=1;g.insets=new Insets(12,4,2,4);
        JLabel h=txt("Welcome Back!",new Font("Segoe UI",Font.BOLD,26),LBLUE);
        h.setHorizontalAlignment(SwingConstants.CENTER);card.add(h,g);
        g.gridy=2;g.insets=new Insets(2,4,16,4);
        JLabel s=txt("Select your role to continue",F_BODY,LMUT);
        s.setHorizontalAlignment(SwingConstants.CENTER);card.add(s,g);

        g.gridy=3;g.insets=new Insets(4,4,10,4);
        card.add(roleRow("Student","Find internships and track your progress",
            ()->{ authRole="STUDENT";showPage("login"); }),g);
        g.gridy=4;g.insets=new Insets(0,4,10,4);
        card.add(roleRow("Company","Post internships, view candidates",
            ()->{ authRole="COMPANY";showPage("login"); }),g);
        g.gridy=5;g.insets=new Insets(0,4,12,4);
        card.add(roleRow("Admin","Manage users, reports and settings",
            ()->{ authRole="ADMIN";showPage("login"); }),g);

        g.gridy=6;g.insets=new Insets(4,4,4,4);
        JLabel reg=txt("New here? Create a free account",F_BODY,LBLUE);
        reg.setHorizontalAlignment(SwingConstants.CENTER);
        reg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        reg.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showPage("register"); } });
        card.add(reg,g);

        prefW(card,560);
        root.add(card,new GridBagConstraints());
        return root;
    }
    JComponent roleRow(String name,String desc,final Runnable act){
        final DCard p=new DCard(new BorderLayout(14,0),CARD,10,null);
        p.setBorder(new EmptyBorder(10,14,10,14));
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        p.add(rAvatar(name,38,LBLUE),BorderLayout.WEST);
        JPanel mid=boxY();
        mid.add(txt(name,F_H2,LTXT));
        mid.add(txt(desc,F_SMALL,LMUT));
        p.add(mid,BorderLayout.CENTER);
        p.add(txt(">",new Font("Segoe UI",Font.BOLD,16),LMUT),BorderLayout.EAST);
        p.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ p.lnc=LBLUE;p.repaint(); }
            public void mouseExited(MouseEvent e){ p.lnc=null;p.repaint(); }
            public void mouseClicked(MouseEvent e){ act.run(); }
        });
        return p;
    }

    /* ================= LOGIN ================= */
    JComponent pageLogin(){
        JPanel root=new JPanel(new GridBagLayout());
        root.setBackground(APPBG);
        DCard card=card(new GridBagLayout());
        card.setBorder(new EmptyBorder(24,30,24,30));
        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=0;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;

        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.add(backBtn(),BorderLayout.WEST);
        top.add(txt("As: "+authRole.charAt(0)+authRole.substring(1).toLowerCase(),F_SMALL,LBLUE),BorderLayout.EAST);
        card.add(top,g);

        g.gridy=1;g.insets=new Insets(8,4,0,4);
        JLabel h=txt("InternConnect",F_H3,LBLUE);h.setHorizontalAlignment(SwingConstants.CENTER);card.add(h,g);
        g.gridy=2;g.insets=new Insets(2,4,0,4);
        JLabel t=txt("Login",new Font("Segoe UI",Font.BOLD,26),LBLUE);
        t.setHorizontalAlignment(SwingConstants.CENTER);card.add(t,g);
        g.gridy=3;g.insets=new Insets(2,4,10,4);
        JLabel s=txt("Access your account",F_SMALL,LMUT);
        s.setHorizontalAlignment(SwingConstants.CENTER);card.add(s,g);

        g.gridy=4;g.insets=new Insets(8,4,3,4);card.add(txt("Email / Username",F_SMALL,LMUT),g);
        g.gridy=5;g.insets=new Insets(0,4,6,4);
        final JTextField tfMail=lField();card.add(tfMail,g);
        g.gridy=6;g.insets=new Insets(0,4,3,4);card.add(txt("Password",F_SMALL,LMUT),g);
        g.gridy=7;g.insets=new Insets(0,4,0,4);
        final JPasswordField tfPass=lPass();card.add(tfPass,g);

        if(!lastRegisteredEmail.isEmpty()&&lastRegisteredRole.equals(authRole)){
            tfMail.setText(lastRegisteredEmail);
            if(!lastRegisteredPass.isEmpty()) tfPass.setText(lastRegisteredPass);
        }

        g.gridy=8;g.insets=new Insets(4,4,2,4);
        final JLabel errL=txt(" ",F_SMALL,RED);card.add(errL,g);

        g.gridy=9;g.insets=new Insets(4,4,4,4);
        JPanel rm=new JPanel(new BorderLayout());rm.setOpaque(false);
        JCheckBox cb=new JCheckBox("Remember me");cb.setFont(F_SMALL);
        cb.setOpaque(false);cb.setForeground(LMUT);
        JLabel fp=txt("Forgot password?",F_SMALL,LBLUE);fp.setCursor(new Cursor(Cursor.HAND_CURSOR));
                fp.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){
            forgotPasswordDialog();
         } });
        rm.add(cb,BorderLayout.WEST);rm.add(fp,BorderLayout.EAST);
        card.add(rm,g);

        g.gridy=10;g.insets=new Insets(8,4,4,4);
        JButton bl=primaryBtn("SIGN IN");
        bl.setBorder(new EmptyBorder(12,20,12,20));
        card.add(bl,g);

        g.gridy=11;g.insets=new Insets(12,4,2,4);
        JLabel reg=txt("Don't have an account? Register",F_SMALL,LBLUE);
        reg.setHorizontalAlignment(SwingConstants.CENTER);reg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        reg.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showPage("register"); } });
        card.add(reg,g);

        KeyAdapter clear=new KeyAdapter(){ public void keyReleased(KeyEvent e){ errL.setText(" "); } };
        tfMail.addKeyListener(clear);tfPass.addKeyListener(clear);

        bl.addActionListener(e->{
            String m=tfMail.getText().trim(),pw=new String(tfPass.getPassword());
            if(m.isEmpty()||pw.isEmpty()){ errL.setText("Please fill in both fields!");return; }
            IcUser found=null;
            for(IcUser u:users)
                if(u.role.equals(authRole)&&u.email.trim().equalsIgnoreCase(m)&&u.password.equals(pw)) found=u;
            if(found==null){ errL.setText("Invalid email or password");return; }
            session=found;backStack.clear();
            lastRegisteredEmail="";lastRegisteredPass="";lastRegisteredRole="";
            navigateTo("dash",false);
        });

        prefW(card,450);
        root.add(card,new GridBagConstraints());
        return root;
    }
         /* ================= FORGOT PASSWORD (self reset) ================= */
    void forgotPasswordDialog(){
        final JDialog d=new JDialog(this,"Forgot Password",true);
        d.setSize(480,420);
        d.setLocationRelativeTo(this);
        JPanel root=new JPanel(new GridBagLayout());
        root.setBackground(APPBG);
        final DCard card=card(new GridBagLayout());
        card.setBorder(new EmptyBorder(22,28,22,28));

        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=0;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;

        g.gridy=0;
        card.add(txt("Reset Your Password",new Font("Segoe UI",Font.BOLD,20),LBLUE),g);
        g.gridy=1;g.insets=new Insets(6,4,12,4);
        card.add(txt("Enter your registered email to verify your account.",F_SMALL,LMUT),g);

        g.gridy=2;g.insets=new Insets(0,4,3,4);
        card.add(txt("Registered Email ("+authRole.charAt(0)+authRole.substring(1).toLowerCase()+")",F_SMALL,LMUT),g);
        g.gridy=3;g.insets=new Insets(0,4,8,4);
        final JTextField fMail=lField();
        card.add(fMail,g);

        g.gridy=4;g.insets=new Insets(4,4,2,4);
        final JLabel errL=txt(" ",F_SMALL,RED);
        card.add(errL,g);

        g.gridy=5;g.insets=new Insets(10,4,0,4);
        JPanel bp1=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp1.setOpaque(false);
        JButton cc=ghostBtn("Cancel");cc.addActionListener(e->d.dispose());
        JButton vt=primaryBtn("VERIFY EMAIL");
        bp1.add(cc);bp1.add(vt);
        card.add(bp1,g);

        vt.addActionListener(e->{
            String mail=fMail.getText().trim();
            if(mail.isEmpty()){ errL.setText("Email likhun!");return; }
            IcUser found=null;
            for(IcUser u:users)
                if(u.role.equals(authRole)&&u.email.trim().equalsIgnoreCase(mail)) found=u;
            if(found==null){
                errL.setText("Ei email e kono "+authRole.toLowerCase()+" account pay nai!");
                return;
            }
            /* FIX: effectively-final copy - inner lambda eta capture korte parbe */
            final IcUser target=found;

            /* Step 2: notun password set */
            card.removeAll();
            GridBagConstraints g2=new GridBagConstraints();
            g2.gridx=0;g2.gridy=0;g2.weightx=1;g2.fill=GridBagConstraints.HORIZONTAL;
            g2.gridy=0;
            card.add(txt("Account Verified",new Font("Segoe UI",Font.BOLD,20),GREEN),g2);
            g2.gridy=1;g2.insets=new Insets(6,4,12,4);
            card.add(txt("Account: "+target.name+"  ("+target.email+")",F_BODY,LTXT),g2);

            g2.gridy=2;g2.insets=new Insets(0,4,3,4);
            card.add(txt("New Password (min 4 characters)",F_SMALL,LMUT),g2);
            g2.gridy=3;g2.insets=new Insets(0,4,8,4);
            final JPasswordField fNew=lPass();
            card.add(fNew,g2);

            g2.gridy=4;g2.insets=new Insets(0,4,3,4);
            card.add(txt("Confirm New Password",F_SMALL,LMUT),g2);
            g2.gridy=5;g2.insets=new Insets(0,4,8,4);
            final JPasswordField fCon=lPass();
            card.add(fCon,g2);

            g2.gridy=6;g2.insets=new Insets(4,4,2,4);
            final JLabel e2=txt(" ",F_SMALL,RED);
            card.add(e2,g2);

            g2.gridy=7;g2.insets=new Insets(10,4,0,4);
            JPanel bp2=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp2.setOpaque(false);
            JButton back=ghostBtn("Back");
            back.addActionListener(ev->{ d.dispose(); forgotPasswordDialog(); });
            JButton rst=primaryBtn("RESET PASSWORD");
            bp2.add(back);bp2.add(rst);
            card.add(bp2,g2);
            card.revalidate();card.repaint();

            rst.addActionListener(ev->{
                String p1=new String(fNew.getPassword()).trim();
                String p2=new String(fCon.getPassword()).trim();
                if(p1.length()<4){ e2.setText("Password minimum 4 characters hote hobe!");return; }
                if(!p1.equals(p2)){ e2.setText("Passwords do not match!");return; }
                target.password=p1;
                dbUpdateUser(target);
                notify(target.id,"Password Reset",
                    "You reset your password via Forgot Password. Please login with the new password.",ORNG);
                JOptionPane.showMessageDialog(d,
                    "Password reset SUCCESSFUL!\n\nLogin with your new password.",
                    "Success",JOptionPane.INFORMATION_MESSAGE);
                d.dispose();
                showPage("login");
            });
        });

        root.add(card,new GridBagConstraints());
        d.add(root);
        d.setVisible(true);
    }

    /* ================= REGISTER (Student + Company only) ================= */
    JComponent pageRegister(){
        JPanel root=new JPanel(new GridBagLayout());
        root.setBackground(APPBG);
        DCard card=card(new GridBagLayout());
        card.setBorder(new EmptyBorder(24,30,24,30));
        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=0;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;

        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.add(backBtn(),BorderLayout.WEST);
        card.add(top,g);

        g.gridy=1;g.insets=new Insets(8,4,0,4);
        JLabel h=txt("InternConnect",F_H3,LBLUE);h.setHorizontalAlignment(SwingConstants.CENTER);card.add(h,g);
        g.gridy=2;g.insets=new Insets(2,4,12,4);
        JLabel t=txt("Create Your Account",new Font("Segoe UI",Font.BOLD,24),LBLUE);
        t.setHorizontalAlignment(SwingConstants.CENTER);card.add(t,g);

        g.gridy=3;g.insets=new Insets(0,4,5,4);card.add(txt("I am a",F_SMALL,LMUT),g);
        g.gridy=4;g.insets=new Insets(0,4,12,4);
        final PillToggle bS=new PillToggle("Student");
        final PillToggle bC=new PillToggle("Company");
        ButtonGroup bg=new ButtonGroup();bg.add(bS);bg.add(bC);
        if(authRole.equals("COMPANY")) bC.setSelected(true);
        else bS.setSelected(true);
        JPanel tg=new JPanel(new GridLayout(1,2,8,0));tg.setOpaque(false);
        tg.add(bS);tg.add(bC);
        card.add(tg,g);

        final JTextField fName=lField();
        final JTextField fMail=lField();
        final JPasswordField fPass=lPass(),fPass2=lPass();
        g.gridy=5;g.insets=new Insets(0,4,10,4);card.add(fg("Full Name / Company name *",fName),g);
        g.gridy=6;g.insets=new Insets(0,4,10,4);card.add(fg("Email Address *",fMail),g);
        g.gridy=7;g.insets=new Insets(0,4,10,4);card.add(fg("Password *",fPass),g);
        g.gridy=8;g.insets=new Insets(0,4,12,4);card.add(fg("Confirm Password *",fPass2),g);

        /* photo upload */
        final String[] photoHold=new String[]{""};
        JButton upPh=new DBtn("Upload Photo",null,LTXT,LLNE,true,F_SMALL,7,12);
        final JLabel phName=txt("No photo selected",F_SMALL,LMUT);
        upPh.addActionListener(e->{
            String f=pickFile("Image files","jpg","jpeg","png","gif");
            if(f!=null){ photoHold[0]=f;phName.setText(new File(f).getName()); }
        });
        JPanel phRow=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));phRow.setOpaque(false);
        phRow.add(upPh);phRow.add(phName);
        g.gridy=9;g.insets=new Insets(0,4,12,4);
        JPanel phWrap=boxY();
        phWrap.add(txt("Profile Photo (optional)",F_SMALL,LMUT));
        phWrap.add(Box.createVerticalStrut(4));
        phWrap.add(phRow);
        card.add(phWrap,g);

        /* student extras */
        final JComboBox<String> cCountry=lCombo(COUNTRIES);
        final JComboBox<String> cUni=lCombo(UNIS);
        final JComboBox<String> cDept=lCombo(DEPTS);
        final JTextField fStuId=lField(),fSess=lField(),fCgpa=lField(),fPhone=lField();
        final JTextField fSkills=lField(),fGithub=lField(),fLinkedin=lField();
        JPanel st=boxY();
        st.add(fg("Country *",cCountry));st.add(Box.createVerticalStrut(10));
        st.add(fg("University / Institute *",cUni));st.add(Box.createVerticalStrut(10));
        st.add(fg("Department (Discipline) *",cDept));st.add(Box.createVerticalStrut(10));
        st.add(fg("Student ID",fStuId));st.add(Box.createVerticalStrut(10));
        st.add(fg("Academic session (e.g. 2022-23)",fSess));st.add(Box.createVerticalStrut(10));
        st.add(fg("CGPA",fCgpa));st.add(Box.createVerticalStrut(10));
        st.add(fg("Phone",fPhone));st.add(Box.createVerticalStrut(10));
        st.add(fg("Skills (comma separated)",fSkills));st.add(Box.createVerticalStrut(10));
        st.add(fg("GitHub",fGithub));st.add(Box.createVerticalStrut(10));
        st.add(fg("LinkedIn (optional)",fLinkedin));

        /* company extras */
        final JTextField fInd=lField(),fLoc=lField();
        JPanel cp=boxY();
        cp.add(fg("Industry",fInd));cp.add(Box.createVerticalStrut(10));
        cp.add(fg("Location",fLoc));

        final CardLayout cl=new CardLayout();
        final JPanel extras=new JPanel(cl);extras.setOpaque(false);
        extras.add(st,"S");extras.add(cp,"C");
        g.gridy=10;g.insets=new Insets(0,4,4,4);card.add(extras,g);
        Runnable sync=()->cl.show(extras,bS.isSelected()?"S":"C");
        bS.addActionListener(e->sync.run());
        bC.addActionListener(e->sync.run());
        sync.run();

        g.gridy=11;g.insets=new Insets(4,4,2,4);
        final JLabel rErr=txt(" ",F_SMALL,RED);card.add(rErr,g);

        g.gridy=12;g.insets=new Insets(8,4,4,4);
        JButton sub=primaryBtn("CREATE ACCOUNT");
        sub.setBorder(new EmptyBorder(12,20,12,20));
        card.add(sub,g);

        g.gridy=13;g.insets=new Insets(10,4,2,4);
        JLabel li=txt("Already have an account? Login",F_SMALL,LBLUE);
        li.setHorizontalAlignment(SwingConstants.CENTER);li.setCursor(new Cursor(Cursor.HAND_CURSOR));
        li.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showPage("login"); } });
        card.add(li,g);

        sub.addActionListener(e->{
            String name=fName.getText().trim(),mail=fMail.getText().trim();
            String pw=new String(fPass.getPassword()),pw2=new String(fPass2.getPassword());
            if(name.isEmpty()||mail.isEmpty()||pw.isEmpty()){ rErr.setText("Please fill all required fields (*).");return; }
            if(!pw.equals(pw2)){ rErr.setText("Passwords do not match!");return; }
            for(IcUser u:users) if(u.email.equalsIgnoreCase(mail)){ rErr.setText("Email already registered!");return; }
            String role=bS.isSelected()?"STUDENT":"COMPANY";
            IcUser nu=new IcUser(seqUser++,name,mail,pw,role);
            nu.photoPath=photoHold[0];
            if(role.equals("STUDENT")){
                nu.country=(String)cCountry.getSelectedItem();
                nu.university=(String)cUni.getSelectedItem();
                nu.dept=(String)cDept.getSelectedItem();
                nu.studentId=fStuId.getText().trim();
                nu.sess=fSess.getText().trim();
                nu.cgpa=fCgpa.getText().trim();
                nu.phone=fPhone.getText().trim();
                nu.skills=fSkills.getText().trim();
                nu.github=fGithub.getText().trim();
                nu.linkedin=fLinkedin.getText().trim();
            } else {
                nu.industry=fInd.getText().trim();
                nu.location=fLoc.getText().trim();
            }
            users.add(nu);
            dbInsertUser(nu);
            notify(nu.id,"Welcome to InternConnect!",
                "Your "+role.toLowerCase()+" account has been created successfully.",LBLUE);
            for(IcUser au:users)
                if(au.role.equals("ADMIN"))
                    notify(au.id,"New User Registered",name+" ("+role.toLowerCase()+") has registered.",LBLUE);
            lastRegisteredEmail=mail;lastRegisteredPass=pw;lastRegisteredRole=role;
            authRole=role;
            showPage("login");
        });

        prefW(card,480);
        root.add(card,new GridBagConstraints());
        return wrapScroll(root);
    }

    class PillToggle extends JToggleButton {
        PillToggle(String t){
            super(t);setFont(F_H3);
            setContentAreaFilled(false);setFocusPainted(false);setBorderPainted(false);
            setOpaque(false);setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9,18,9,18));
        }
        protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D rr=new RoundRectangle2D.Double(0,0,getWidth()-1,getHeight()-1,8,8);
            if(isSelected()){
                g2.setColor(LBLUE);g2.fill(rr);
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(getModel().isRollover()?new Color(241,245,249):CARD);
                g2.fill(rr);
                g2.setColor(LLNE);g2.draw(rr);
                g2.setColor(LTXT);
            }
            FontMetrics fm=g2.getFontMetrics(getFont());
            g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                (getHeight()+fm.getAscent()-fm.getDescent())/2);
            g2.dispose();
        }
    }

    /* ================= DASHBOARD ================= */
    JComponent statCardL(String num,String label,String sub){
        DCard p=card(new BorderLayout());
        JPanel col=boxY();
        JLabel n=txt(num,new Font("Segoe UI",Font.BOLD,30),LBLUE);n.setAlignmentX(0f);
        JLabel l=txt(label,F_H2,LTXT);l.setAlignmentX(0f);
        JLabel s=txt(sub,F_SMALL,LMUT);s.setAlignmentX(0f);
        col.add(n);col.add(Box.createVerticalStrut(2));col.add(l);col.add(s);
        p.add(col,BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(120,116));
        return p;
    }
    JComponent welcomeStrip(String sub){
        DCard p=new DCard(new BorderLayout(14,0),CARD,10,null);
        p.setBorder(new EmptyBorder(14,18,14,18));
        p.add(stripeV(LBLUE),BorderLayout.WEST);
        JPanel t=boxY();
        t.add(txt("Welcome to InternConnect",new Font("Segoe UI",Font.BOLD,16),LTXT));
        t.add(txt(sub,F_SMALL,LMUT));
        if(session.role.equals("STUDENT")){
            t.add(Box.createVerticalStrut(10));
            int pct=profilePct(session);
            JPanel pw=new JPanel(new BorderLayout(12,0));pw.setOpaque(false);
            pw.add(lProgress(pct),BorderLayout.CENTER);
            String tip=pct>=100?"Complete!":"  -  fill Profile Builder to increase";
            JLabel pl=txt("Profile: "+pct+"%"+tip,F_SMALL,pct>=80?GREEN:ORNG);
            pl.setPreferredSize(new Dimension(260,20));
            pw.add(pl,BorderLayout.EAST);
            t.add(pw);
        }
        p.add(t,BorderLayout.CENTER);
        return p;
    }
    JComponent notifCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("Latest Notifications"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(int i=notifs.size()-1;i>=0&&n<4;i--){
            IcNotif x=notifs.get(i);
            if(x.userId!=session.id) continue;
            p.add(txt("\u2022  "+x.title+"  ("+x.date+")",F_BODY,LTXT));
            p.add(Box.createVerticalStrut(6));
            n++;
        }
        if(n==0) p.add(txt("No notifications yet.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent recentJobsCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("Recent Internship Posts"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(int i=jobs.size()-1;i>=0&&n<4;i--){
            IcJob j=jobs.get(i);
            p.add(txt(j.title,F_H3,LTXT));
            p.add(txt(companyOf(j)+" - "+j.dept,F_SMALL,LMUT));
            p.add(Box.createVerticalStrut(7));
            n++;
        }
        if(n==0) p.add(txt("No posts yet.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent upcomingCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("Upcoming Interviews"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(IcApp a:apps){
            if(a.studentId!=session.id) continue;
            boolean rel=a.status.equals("Interview")||a.status.equals("Selected")||a.offer.equals("Offered");
            if(!rel) continue;
            IcJob j=jobById(a.jobId);
            if(j==null) continue;
            String when=a.offer.equals("Offered")
                ?("Date: "+a.offerDate+" at "+a.offerTime)
                :"Date: To be announced";
            JPanel row=new JPanel(new BorderLayout(8,0));row.setOpaque(false);
            JPanel t=boxY();
            t.add(txt(j.title,F_H3,LTXT));
            t.add(txt(when+" - "+companyOf(j),F_SMALL,LMUT));
            row.add(t,BorderLayout.CENTER);
            JButton vd=ghostBtn("View Details");
            final String msg=j.title+"\nCompany: "+companyOf(j)+"\nStatus: "+a.status
                +(a.offer.equals("Offered")?("\nOffer: "+a.offerDate+" at "+a.offerTime):"");
            vd.addActionListener(e->info(msg));
            row.add(vd,BorderLayout.EAST);
            p.add(row);p.add(Box.createVerticalStrut(8));
            n++;
        }
        if(n==0) p.add(txt("No interviews or offers yet.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent recentAppsCompanyCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("Recent Applications"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(int i=apps.size()-1;i>=0&&n<4;i--){
            IcApp a=apps.get(i);
            IcJob j=jobById(a.jobId);
            if(j==null||j.companyId!=session.id) continue;
            IcUser s=userById(a.studentId);
            JPanel row=new JPanel(new BorderLayout(8,0));row.setOpaque(false);
            JPanel t=boxY();
            t.add(txt(s==null?"?":s.name,F_H3,LTXT));
            t.add(txt(j.title+"  |  "+a.status,F_SMALL,LMUT));
            row.add(t,BorderLayout.CENTER);
            JButton vb=smallBtn("View Profile",LBLUE);
            final IcUser fs=s;
            vb.addActionListener(e->{ if(fs!=null) showStudentProfileDialog(fs); });
            row.add(vb,BorderLayout.EAST);
            p.add(row);p.add(Box.createVerticalStrut(8));
            n++;
        }
        if(n==0) p.add(txt("No applications yet.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent companyPostsCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("My Internship Posts"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(int i=jobs.size()-1;i>=0&&n<4;i--){
            IcJob j=jobs.get(i);
            if(j.companyId!=session.id) continue;
            p.add(txt(j.title,F_H3,LTXT));
            p.add(txt(jobAppCount(j.id)+" applicant(s)  |  "+j.paid,F_SMALL,LMUT));
            p.add(Box.createVerticalStrut(7));
            n++;
        }
        if(n==0) p.add(txt("No posts yet. Use Post Internship.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent recentUsersCard(){
        DCard c=card(new BorderLayout(0,10));
        c.add(secHead("Recent Registered Users"),BorderLayout.NORTH);
        JPanel p=boxY();
        int n=0;
        for(int i=users.size()-1;i>=0&&n<4;i--){
            IcUser u=users.get(i);
            p.add(txt(u.name,F_H3,LTXT));
            p.add(txt(u.role.charAt(0)+u.role.substring(1).toLowerCase()+"  |  "+u.email,F_SMALL,LMUT));
            p.add(Box.createVerticalStrut(7));
            n++;
        }
        if(n==0) p.add(txt("No users.",F_BODY,LMUT));
        c.add(p,BorderLayout.CENTER);
        return c;
    }
    JComponent pageHome(){
        boolean isStudent=session.role.equals("STUDENT");
        boolean isCompany=session.role.equals("COMPANY");

        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;

        String sub=isStudent
            ?"Internships, applications, interviews - apply with one click and track everything here."
            :isCompany
            ?"Post internships, review applicants and manage offers from one place."
            :"Monitor students, companies and internship posts across the platform.";
        main.add(welcomeStrip(sub),gbcRow(y++,14));

        JPanel grid=new JPanel(new GridLayout(2,3,14,14));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(100,250));
        if(isStudent){
            grid.add(statCardL(profilePct(session)+"%","Profile Score","Based on your info"));
            grid.add(statCardL(String.valueOf(studentStatus(session.id,"Applied")),"Applied","Total applications"));
            grid.add(statCardL(String.valueOf(studentStatus(session.id,"Shortlisted")),"Shortlisted","You are in shortlist"));
            grid.add(statCardL(String.valueOf(studentStatus(session.id,"Interview")),"Interviews","Interview rounds"));
            grid.add(statCardL(String.valueOf(studentStatus(session.id,"Selected")+myOffers(session.id)),
                "Offers","Received offers"));
            grid.add(statCardL(String.valueOf(jobs.size()),"Internships","Open posts"));
        } else if(isCompany){
            grid.add(statCardL(String.valueOf(companyPostCount(session.id)),"Posts","Live openings"));
            grid.add(statCardL(String.valueOf(appsToCompany(session.id)),"Applications","Total received"));
            grid.add(statCardL(String.valueOf(companyInReview(session.id)),"In Review","Shortlisted + Interview"));
            grid.add(statCardL(String.valueOf(offersSent(session.id)),"Offers Sent","To selected interns"));
            grid.add(statCardL(String.valueOf(countRole("STUDENT")),"Students","On the platform"));
            grid.add(statCardL(String.valueOf(reps.size()),"Reports","Your evaluations"));
        } else {
            grid.add(statCardL(String.valueOf(countRole("STUDENT")),"Students","Registered"));
            grid.add(statCardL(String.valueOf(countRole("COMPANY")),"Companies","Registered"));
            grid.add(statCardL(String.valueOf(jobs.size()),"Internships","Posted"));
            grid.add(statCardL(String.valueOf(apps.size()),"Applications","Total"));
            grid.add(statCardL(String.valueOf(reps.size()),"Reports","Evaluations"));
            grid.add(statCardL(String.valueOf(notifs.size()),"Notifications","System-wide"));
        }
        main.add(grid,gbcRow(y++,14));

        JPanel two=new JPanel(new GridLayout(1,2,14,0));
        two.setOpaque(false);
        if(isStudent){ two.add(upcomingCard());two.add(recentJobsCard()); }
        else if(isCompany){ two.add(recentAppsCompanyCard());two.add(companyPostsCard()); }
        else { two.add(recentUsersCard());two.add(recentJobsCard()); }
        main.add(two,gbcRow(y++,14));

        main.add(notifCard(),gbcRow(y,0));
        return main;
    }

    /* ================= MY PROFILE ================= */
    JComponent pageProfile(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;

        DCard b=card(new BorderLayout(18,0));
        b.add(avatar(session,72),BorderLayout.WEST);
        JPanel bc=boxY();
        bc.add(txt(session.name,new Font("Segoe UI",Font.BOLD,22),LTXT));
        bc.add(Box.createVerticalStrut(4));
        bc.add(txt(session.email,F_BODY,LMUT));
        bc.add(Box.createVerticalStrut(8));
        JPanel chips=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));chips.setOpaque(false);
        Color rc=session.role.equals("STUDENT")?LBLUE:session.role.equals("COMPANY")?GREEN:ORNG;
        chips.add(chip(session.role,rc,fgOn(rc)));
        if(!session.dept.isEmpty()) chips.add(softChip(session.dept));
        if(!session.cgpa.isEmpty()) chips.add(softChip("CGPA "+session.cgpa));
        if(session.role.equals("STUDENT")) chips.add(softChip("Profile "+profilePct(session)+"%"));
        bc.add(chips);
        b.add(bc,BorderLayout.CENTER);
        JButton ed=primaryBtn("Edit Profile");
        ed.addActionListener(e->doNav("pbuilder"));
        JPanel eb=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));eb.setOpaque(false);eb.add(ed);
        b.add(eb,BorderLayout.EAST);
        main.add(b,gbcRow(y++,16));

        DCard pc=card(new BorderLayout(0,8));
        pc.add(secHead("Profile Completeness  (based on your profile information)"),BorderLayout.NORTH);
        pc.add(lProgress(profilePct(session)),BorderLayout.CENTER);
        main.add(pc,gbcRow(y++,16));

        DCard ac=card(new BorderLayout(0,12));
        ac.add(secHead("Academic Information"),BorderLayout.NORTH);
        JPanel ag=new JPanel(new GridLayout(0,2,16,10));ag.setOpaque(false);
        ag.add(kv("University",session.university));
        ag.add(kv("Department",session.dept));
        ag.add(kv("Student ID",session.studentId));
        ag.add(kv("Session",session.sess));
        ag.add(kv("Current Year",session.currentYear));
        ag.add(kv("Current Semester",session.currentSemester));
        ag.add(kv("CGPA",session.cgpa));
        ag.add(kv("Expected Graduation",session.expectedGrad));
        ac.add(ag,BorderLayout.CENTER);
        JPanel deg=boxY();
        deg.add(Box.createVerticalStrut(10));
        deg.add(kv("Degree Summary",session.degreeSummary));
        deg.add(Box.createVerticalStrut(8));
        deg.add(kv("HSC",session.hsc));
        deg.add(Box.createVerticalStrut(8));
        deg.add(kv("SSC",session.ssc));
        ac.add(deg,BorderLayout.SOUTH);
        main.add(ac,gbcRow(y++,16));

        DCard kc=card(new BorderLayout(0,12));
        kc.add(secHead("Skills"),BorderLayout.NORTH);
        JPanel sk=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));sk.setOpaque(false);
        if(session.skills.trim().isEmpty()) sk.add(txt("-",F_BODY,LMUT));
        else for(String sp:session.skills.split(",")){
            String t=sp.trim();if(t.isEmpty()) continue;
            sk.add(softChip(t));
        }
        kc.add(sk,BorderLayout.CENTER);
        main.add(kc,gbcRow(y++,16));

        DCard lc=card(new BorderLayout(0,12));
        lc.add(secHead("Links & Documents  (click Open)"),BorderLayout.NORTH);
        JPanel lg=new JPanel(new GridLayout(0,2,16,8));lg.setOpaque(false);
        lg.add(linkRow("GitHub",session.github,()->browse(session.github)));
        lg.add(linkRow("LinkedIn",session.linkedin,()->browse(session.linkedin)));
        lg.add(linkRow("Portfolio",session.portfolio,()->browse(session.portfolio)));
        lg.add(linkRow("Resume URL",session.resumeUrl,()->browse(session.resumeUrl)));
        lg.add(linkRow("CV File",session.cvPath,()->openFile(session.cvPath)));
        lg.add(linkRow("ID Card",session.idCardPath,()->openFile(session.idCardPath)));
        lc.add(lg,BorderLayout.CENTER);
        main.add(lc,gbcRow(y++,16));

        DCard cc=card(new BorderLayout(0,12));
        cc.add(secHead("Certificates"),BorderLayout.NORTH);
        JPanel cep=boxY();
        if(session.certificates.isEmpty()) cep.add(txt("No certificates added yet.",F_BODY,LMUT));
        else for(String c:session.certificates) cep.add(txt("\u2022  "+c,F_BODY,LTXT));
        cc.add(cep,BorderLayout.CENTER);
        main.add(cc,gbcRow(y,0));

        return main;
    }
    JComponent linkRow(String name,String val,Runnable act){
        JPanel p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        JLabel kn=txt(name,F_SMALL,LMUT);kn.setPreferredSize(new Dimension(110,24));
        p.add(kn,BorderLayout.WEST);
        boolean has=val!=null&&!val.isEmpty();
        p.add(txt(has?val:"Not provided",F_BODY,has?LBLUE:LMUT),BorderLayout.CENTER);
        if(has){
            JButton ob=smallBtn("Open",LBLUE);
            ob.addActionListener(e->act.run());
            p.add(ob,BorderLayout.EAST);
        }
        return p;
    }

    /* ================= PROFILE BUILDER ================= */
    JComponent pageProfileBuilder(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Profile Builder",
            +profilePct(session)+"%"),gbcRow(y++,16));

        DCard card2=card(new BorderLayout(0,12));
        JPanel form=boxY();

        final JComboBox<String> cU=lCombo(UNIS),cD=lCombo(DEPTS),cC=lCombo(COUNTRIES);
        final JTextField fId=lField(),fSe=lField(),fGr=lField(),fCg=lField(),fPh=lField();
        final JComboBox<String> cY=lCombo(YEARS),cS=lCombo(SEMS);
        final JTextField fGh=lField(),fLi=lField(),fPo=lField(),fRe=lField();
        final JTextArea fSk=lArea(3);
        final JTextArea fCe=lArea(3);
        final JTextField fDg=lField(),fH=lField(),fS=lField();

        selectCombo(cU,session.university);selectCombo(cD,session.dept);selectCombo(cC,session.country);
        selectCombo(cY,session.currentYear);selectCombo(cS,session.currentSemester);
        fId.setText(session.studentId);fSe.setText(session.sess);fGr.setText(session.expectedGrad);
        fCg.setText(session.cgpa);fPh.setText(session.phone);
        fGh.setText(session.github);fLi.setText(session.linkedin);fPo.setText(session.portfolio);
        fRe.setText(session.resumeUrl);fSk.setText(session.skills);
        fDg.setText(session.degreeSummary);fH.setText(session.hsc);fS.setText(session.ssc);
        fCe.setText(joinCerts(session));

        form.add(secHead("Academic Information"));
        form.add(Box.createVerticalStrut(8));
        form.add(row2(fg("University",cU),fg("Department",cD)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Country",cC),fg("Student ID",fId)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Session",fSe),fg("Current Year",cY)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Current Semester",cS),fg("Expected Graduation (YYYY-MM-DD)",fGr)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("CGPA",fCg),fg("Phone",fPh)));
        form.add(Box.createVerticalStrut(12));
        form.add(secHead("Links & Skills"));
        form.add(Box.createVerticalStrut(8));
        form.add(row2(fg("GitHub",fGh),fg("LinkedIn",fLi)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Portfolio",fPo),fg("Resume URL",fRe)));
        form.add(Box.createVerticalStrut(10));
        form.add(fg("Skills (comma separated)",fSk));
        form.add(Box.createVerticalStrut(12));
        form.add(secHead("Education Details"));
        form.add(Box.createVerticalStrut(8));
        form.add(row2(fg("Degree Summary",fDg),fg("HSC",fH)));
        form.add(Box.createVerticalStrut(10));
        form.add(fg("SSC",fS));
        form.add(Box.createVerticalStrut(12));
        form.add(secHead("Documents & Certificates"));
        form.add(Box.createVerticalStrut(8));

        final JLabel phL=new JLabel(session.photoPath.isEmpty()?"No photo uploaded":session.photoPath);
        final JLabel cvL=new JLabel(session.cvPath.isEmpty()?"No CV uploaded":session.cvPath);
        final JLabel idL=new JLabel(session.idCardPath.isEmpty()?"No ID card uploaded":session.idCardPath);
        for(JLabel l:new JLabel[]{phL,cvL,idL}){ l.setFont(F_SMALL);l.setForeground(LMUT); }
        JPanel upRow1=new JPanel(new BorderLayout(8,0));upRow1.setOpaque(false);
        JButton upPh=ghostBtn("Upload Photo");
        upPh.addActionListener(e->{ String f=pickFile("Image files","jpg","jpeg","png","gif");
            if(f!=null){ session.photoPath=f;phL.setText(f);dbUpdateUser(session); } });
        upRow1.add(upPh,BorderLayout.WEST);upRow1.add(phL,BorderLayout.CENTER);
        JPanel upRow2=new JPanel(new BorderLayout(8,0));upRow2.setOpaque(false);
        JButton upCv=ghostBtn("Upload CV");
        upCv.addActionListener(e->{ String f=pickFile("Documents","pdf","doc","docx");
            if(f!=null){ session.cvPath=f;cvL.setText(f);dbUpdateUser(session); } });
        upRow2.add(upCv,BorderLayout.WEST);upRow2.add(cvL,BorderLayout.CENTER);
        JPanel upRow3=new JPanel(new BorderLayout(8,0));upRow3.setOpaque(false);
        JButton upId=ghostBtn("Upload ID Card");
        upId.addActionListener(e->{ String f=pickFile("Image files","jpg","jpeg","png");
            if(f!=null){ session.idCardPath=f;idL.setText(f);dbUpdateUser(session); } });
        upRow3.add(upId,BorderLayout.WEST);upRow3.add(idL,BorderLayout.CENTER);
        form.add(upRow1);form.add(Box.createVerticalStrut(8));
        form.add(upRow2);form.add(Box.createVerticalStrut(8));
        form.add(upRow3);
        form.add(Box.createVerticalStrut(10));
        form.add(fg("Certificates (one per line)",fCe));

        card2.add(form,BorderLayout.CENTER);
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));btns.setOpaque(false);
        JButton cancel=ghostBtn("Cancel");
        cancel.addActionListener(e->doNav("profile"));
        JButton save=primaryBtn("Save Changes");
        save.addActionListener(e->{
            session.university=(String)cU.getSelectedItem();
            session.dept=(String)cD.getSelectedItem();
            session.country=(String)cC.getSelectedItem();
            session.currentYear=(String)cY.getSelectedItem();
            session.currentSemester=(String)cS.getSelectedItem();
            session.studentId=fId.getText().trim();
            session.sess=fSe.getText().trim();
            session.expectedGrad=fGr.getText().trim();
            session.cgpa=fCg.getText().trim();
            session.phone=fPh.getText().trim();
            session.github=fGh.getText().trim();
            session.linkedin=fLi.getText().trim();
            session.portfolio=fPo.getText().trim();
            session.resumeUrl=fRe.getText().trim();
            session.skills=fSk.getText().trim();
            session.degreeSummary=fDg.getText().trim();
            session.hsc=fH.getText().trim();
            session.ssc=fS.getText().trim();
            session.certificates.clear();
            for(String c:fCe.getText().split("\n")) if(!c.trim().isEmpty()) session.certificates.add(c.trim());
            dbUpdateUser(session);
            int npct=profilePct(session);
            notify(session.id,"Profile Updated","Your profile was saved. Completeness: "+npct+"%",GREEN);
            info("Profile saved successfully!\nProfile Completeness: "+npct+"%");
            doNav("profile");
        });
        btns.add(cancel);btns.add(save);
                card2.add(btns,BorderLayout.SOUTH);
        main.add(capForm(card2),gbcRow(y,0));
        return main;
    }

    /* ================= AVAILABLE INTERNSHIPS (Apply: Paid 75% / Unpaid 60%) ================= */
    JComponent pageInternships(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Available Internships","All internship posts from registered companies - apply from here"),gbcRow(y++,16));

        final JComboBox<String> cbCompany=lCombo(new String[]{"All Companies"});
        for(IcJob j:jobs){
            String cn=companyOf(j);
            boolean exists=false;
            for(int i=0;i<cbCompany.getItemCount();i++) if(cbCompany.getItemAt(i).equals(cn)) exists=true;
            if(!exists) cbCompany.addItem(cn);
        }
        String[] depts=new String[DEPTS_JOB.length+1];
        depts[0]="All";System.arraycopy(DEPTS_JOB,0,depts,1,DEPTS_JOB.length);
        final JComboBox<String> cbDept=lCombo(depts);
        final JComboBox<String> cbStipend=lCombo(new String[]{"All","Paid","Unpaid"});
        final JTextField fSearch=lField();
        fSearch.setPreferredSize(new Dimension(180,34));
        DCard fc=card(new BorderLayout());
        JPanel fp=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));fp.setOpaque(false);
        fp.add(txt("Company:",F_SMALL,LMUT));fp.add(cbCompany);
        fp.add(txt("Department:",F_SMALL,LMUT));fp.add(cbDept);
        fp.add(txt("Stipend:",F_SMALL,LMUT));fp.add(cbStipend);
        fp.add(txt("Search:",F_SMALL,LMUT));fp.add(fSearch);
        fc.add(fp,BorderLayout.CENTER);
        main.add(fc,gbcRow(y++,16));

        final JPanel list=boxY();
        GridBagConstraints gc=gbcRow(y,0);
        gc.weighty=1;gc.fill=GridBagConstraints.BOTH;
        main.add(list,gc);

        Runnable rebuild=()->{
            list.removeAll();
            String fcv=(String)cbCompany.getSelectedItem();
            String fd=(String)cbDept.getSelectedItem();
            String fs=(String)cbStipend.getSelectedItem();
            String q=fSearch.getText().trim().toLowerCase();
            int shown=0;
            for(final IcJob j:jobs){
                if(!fcv.equals("All Companies")&&!companyOf(j).equals(fcv)) continue;
                if(!fd.equals("All")&&!j.dept.equals(fd)) continue;
                if(!fs.equals("All")&&!j.paid.equals(fs)) continue;
                if(!q.isEmpty()&&!(j.title.toLowerCase().contains(q)
                    ||j.skills.toLowerCase().contains(q)
                    ||companyOf(j).toLowerCase().contains(q))) continue;
                list.add(jobCard(j));
                list.add(Box.createVerticalStrut(12));
                shown++;
            }
            if(shown==0){
                DCard em=card(new GridBagLayout());
                em.add(txt("No internships match your filters.",F_BODY,LMUT),new GridBagConstraints());
                list.add(em);
            }
            list.revalidate();list.repaint();
        };
        ActionListener rl=e->rebuild.run();
        cbCompany.addActionListener(rl);cbDept.addActionListener(rl);cbStipend.addActionListener(rl);
        fSearch.addKeyListener(new KeyAdapter(){ public void keyReleased(KeyEvent e){ rebuild.run(); } });
        rebuild.run();
        return main;
    }

    JComponent jobCard(final IcJob j){
        DCard c=card(new BorderLayout(16,0));
        IcUser comp=userById(j.companyId);
        c.add(rAvatar(comp==null?"?":comp.name,52,colorOf(j.companyId)),BorderLayout.WEST);

        JPanel mid=boxY();
        mid.add(txt(j.title,new Font("Segoe UI",Font.BOLD,16),LTXT));
        mid.add(Box.createVerticalStrut(3));
        mid.add(txt(companyOf(j)+"   |   "+j.location+"   |   "+j.type+"   |   "+j.dept,F_SMALL,LMUT));
        mid.add(txt("Duration: "+j.duration+"    |    Schedule: "+j.schedule,F_SMALL,LMUT));
        mid.add(txt("Skills: "+j.skills,F_SMALL,LBLUE));
        c.add(mid,BorderLayout.CENTER);

        JPanel right=boxY();
        boolean paid=j.paid.equals("Paid");
        JPanel w1=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));w1.setOpaque(false);
        w1.add(chip(j.paid,paid?GREEN:ORNG,fgOn(paid?GREEN:ORNG)));
        w1.setAlignmentX(Component.CENTER_ALIGNMENT);
        right.add(w1);
        right.add(Box.createVerticalStrut(6));

        int need=requiredMatch(j);
        int m=matchPct(j,session);
        JLabel ml=txt("Match "+m+"%  (need "+need+"%)",F_SMALL,m>=need?GREEN:RED);
        ml.setAlignmentX(Component.CENTER_ALIGNMENT);
        right.add(ml);
        right.add(Box.createVerticalStrut(6));

        boolean already=appliedBefore(session.id,j.id);
        JButton ap;
        if(already){
            ap=smallBtn("Applied",new Color(148,163,184));
            ap.setEnabled(false);
        } else if(m>=need){
            ap=smallBtn("Apply",LBLUE);
            ap.setToolTipText("You meet the "+need+"% match requirement!");
            ap.addActionListener(e->doApply(j));
        } else {
            ap=smallBtn("Apply",new Color(203,213,225));
            ap.setEnabled(false);
            ap.setToolTipText("Match "+m+"% is below the required "+need+"% for "+j.paid.toLowerCase()+" internships.");
        }
        JPanel w2=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));w2.setOpaque(false);
        w2.add(ap);w2.setAlignmentX(Component.CENTER_ALIGNMENT);
        right.add(w2);
        c.add(right,BorderLayout.EAST);
        return c;
    }

    void doApply(IcJob j){
        IcApp a=new IcApp();
        a.id=seqApp++;a.studentId=session.id;a.jobId=j.id;a.status="Applied";a.date=today();
        apps.add(a);dbInsertApp(a);
        notify(session.id,"Application Submitted",
            "You applied for \""+j.title+"\" at "+companyOf(j)+". Status: Applied.",LBLUE);
        info("Application submitted successfully!\n\n"+j.title+"  ("+j.paid+")\nCompany: "+companyOf(j));
        showPage("internships");
    }

    /* ================= MY APPLICATIONS ================= */
    JComponent pageMyApps(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("My Applications","Track the status of every internship you applied for"),gbcRow(y++,16));

        DefaultTableModel m=model(new Object[]{"App #","Internship","Company","Type","Status","Applied On","Offer"});
        for(IcApp a:apps){
            if(a.studentId!=session.id) continue;
            IcJob j=jobById(a.jobId);
            if(j==null) continue;
            m.addRow(new Object[]{a.id,j.title,companyOf(j),j.paid,a.status,a.date,
                a.offer.equals("Offered")?"Offered ("+a.offerDate+" "+a.offerTime+")":"-"});
        }
        JTable t=lTable(m);
        t.getColumnModel().getColumn(4).setCellRenderer(statusRenderer());
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,340));
        DCard c=card(new BorderLayout(0,10));
        c.add(sp,BorderLayout.CENTER);
        JButton rf=ghostBtn("Refresh");
        rf.addActionListener(e->showPage("myapps"));
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));bp.setOpaque(false);bp.add(rf);
        c.add(bp,BorderLayout.SOUTH);
        main.add(c,gbcRow(y,0));
        return main;
    }
    DefaultTableCellRenderer statusRenderer(){
        return new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tb,Object v,boolean sel,boolean fo,int r,int c){
                Component comp=super.getTableCellRendererComponent(tb,v,sel,fo,r,c);
                comp.setForeground(sel?LBLUE:statusColor(String.valueOf(v)));
                comp.setBackground(sel?LBLUEBG:CARD);
                comp.setFont(F_H3);
                return comp;
            }
        };
    }

    /* ================= INTERVIEWS & OFFERS ================= */
    JComponent pageInterviews(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Interviews & Offers","Your interview invitations and internship offers"),gbcRow(y++,16));

        JPanel list=boxY();
        int cnt=0;
        for(IcApp a:apps){
            if(a.studentId!=session.id) continue;
            boolean relevant=a.status.equals("Interview")||a.status.equals("Selected")||a.offer.equals("Offered");
            if(!relevant) continue;
            IcJob j=jobById(a.jobId);
            if(j==null) continue;
            DCard c=card(new BorderLayout(14,0));
            c.add(rAvatar(j.title,46,colorOf(j.id)),BorderLayout.WEST);
            JPanel mid=boxY();
            mid.add(txt(j.title,F_H2,LTXT));
            mid.add(txt(companyOf(j)+"  |  "+j.location,F_SMALL,LMUT));
            c.add(mid,BorderLayout.CENTER);
            JPanel right=boxY();
            JPanel w=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));w.setOpaque(false);
            w.add(chip(a.status,statusColor(a.status),Color.WHITE));
            right.add(w);
            if(a.offer.equals("Offered")){
                right.add(Box.createVerticalStrut(6));
                JLabel ol=txt("Offer: "+a.offerDate+" at "+a.offerTime,F_H3,GREEN);
                ol.setAlignmentX(Component.CENTER_ALIGNMENT);
                right.add(ol);
            }
            c.add(right,BorderLayout.EAST);
            list.add(c);list.add(Box.createVerticalStrut(12));
            cnt++;
        }
        if(cnt==0){
            DCard em=card(new GridBagLayout());
            em.add(txt("No interviews or offers yet.\nApply to internships to get started!",F_BODY,LMUT),new GridBagConstraints());
            list.add(em);
        }
        GridBagConstraints gc=gbcRow(y,0);
        gc.weighty=1;gc.fill=GridBagConstraints.BOTH;
        main.add(list,gc);
        return main;
    }

    /* ================= NOTIFICATIONS ================= */
    JComponent pageNotifs(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Notifications","All updates about your applications and profile"),gbcRow(y++,16));

        JPanel list=boxY();
        int cnt=0;
        for(int i=notifs.size()-1;i>=0;i--){
            IcNotif n=notifs.get(i);
            if(n.userId!=session.id) continue;
            DCard c=card(new BorderLayout(14,0));
            c.setBorder(new EmptyBorder(12,14,12,14));
            c.add(stripeV(n.c),BorderLayout.WEST);
            JPanel mid=boxY();
            mid.add(txt(n.title,F_H3,LTXT));
            mid.add(txt(n.msg,F_BODY,LMUT));
            c.add(mid,BorderLayout.CENTER);
            c.add(txt(n.date,F_SMALL,LMUT),BorderLayout.EAST);
            list.add(c);list.add(Box.createVerticalStrut(10));
            cnt++;
        }
        if(cnt==0){
            DCard em=card(new GridBagLayout());
            em.add(txt("No notifications yet.",F_BODY,LMUT),new GridBagConstraints());
            list.add(em);
        }
        if(cnt>0){
            JButton clear=ghostBtn("Clear All");
            clear.addActionListener(e->{
                int ok=JOptionPane.showConfirmDialog(this,"Clear all notifications?","Confirm",JOptionPane.YES_NO_OPTION);
                if(ok==JOptionPane.YES_OPTION){
                    for(int i=notifs.size()-1;i>=0;i--) if(notifs.get(i).userId==session.id) notifs.remove(i);
                    dbClearNotifs(session.id);
                    showPage("notif");
                }
            });
            JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));bp.setOpaque(false);bp.add(clear);
            main.add(bp,gbcRow(y++,10));
        }
        GridBagConstraints gc=gbcRow(y,0);
        gc.weighty=1;gc.fill=GridBagConstraints.BOTH;
        main.add(list,gc);
        return main;
    }

    /* ================= COMPANY : POST INTERNSHIP ================= */
    JComponent pagePostJob(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Post Internship","Publish a new paid or unpaid internship opening"),gbcRow(y++,16));

        DCard card2=card(new BorderLayout(0,12));
        JPanel form=boxY();

        final JTextField fT=lField(),fL=lField(),fS=lField(),fSk=lField(),fD=lField();
        final JComboBox<String> cP=lCombo(new String[]{"Paid","Unpaid"});
        final JComboBox<String> cDep=lCombo(DEPTS_JOB);
        final JComboBox<String> cDur=lCombo(DURATIONS);
        final JComboBox<String> cSch=lCombo(SCHEDULES);
        final JTextArea fDe=lArea(4);

        form.add(row2(fg("Internship Title *",fT),fg("Location (On-site / Remote / Hybrid / City)",fL)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Stipend Type",cP),fg("Salary / Stipend (if Paid)",fS)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Department",cDep),fg("Application Deadline (YYYY-MM-DD) *",fD)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Duration",cDur),fg("Schedule",cSch)));
        form.add(Box.createVerticalStrut(10));
        form.add(fg("Required Skills (comma separated) *",fSk));
        form.add(Box.createVerticalStrut(10));
        form.add(fg("Description",fDe));
        cP.addItemListener(e->fS.setEnabled(cP.getSelectedItem().equals("Paid")));

        card2.add(form,BorderLayout.CENTER);
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp.setOpaque(false);
        JButton post=primaryBtn("POST INTERNSHIP");
        post.addActionListener(e->{
            if(fT.getText().trim().isEmpty()||fSk.getText().trim().isEmpty()||fD.getText().trim().isEmpty()){
                err("Title, Skills and Deadline are required!");return;
            }
            IcJob j=new IcJob();
            j.id=seqJob++;j.companyId=session.id;
            j.title=fT.getText().trim();
            j.type="Internship";
            j.paid=(String)cP.getSelectedItem();
            j.location=fL.getText().trim().isEmpty()?"On-site":fL.getText().trim();
            j.salary=j.paid.equals("Paid")?(fS.getText().trim().isEmpty()?"Negotiable":fS.getText().trim()):"";
            j.dept=(String)cDep.getSelectedItem();
            j.duration=(String)cDur.getSelectedItem();
            j.schedule=(String)cSch.getSelectedItem();
            j.skills=fSk.getText().trim();
            j.deadline=fD.getText().trim();
            j.description=fDe.getText().trim();
            jobs.add(j);dbInsertJob(j);
            for(IcUser u:users)
                if(u.role.equals("STUDENT"))
                    notify(u.id,"New Internship Posted","\""+j.title+"\" at "+session.name+" ("+j.paid+"). Match your skills and apply!",LBLUE);
            info("Internship posted successfully!\nStudents have been notified.");
            showPage("dash");
        });
        bp.add(post);
        card2.add(bp,BorderLayout.SOUTH);
        main.add(card2,gbcRow(y,0));
        return main;
    }

    /* ================= COMPANY : APPLICATIONS ================= */
    JComponent pageCompanyApps(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Applications","Review applicants - view full student profile, CV, GitHub & resume"),gbcRow(y++,16));

        final List<IcApp> shown=new ArrayList<>();
        final DefaultTableModel m=model(new Object[]{"App #","Student","Internship","Status","Applied On","Offer"});
        for(IcApp a:apps){
            IcJob j=jobById(a.jobId);
            if(j==null||j.companyId!=session.id) continue;
            IcUser s=userById(a.studentId);
            shown.add(a);
            m.addRow(new Object[]{a.id,s==null?"?":s.name,j.title,a.status,a.date,
                a.offer.equals("Offered")?"Offered ("+a.offerDate+" "+a.offerTime+")":"-"});
        }
        final JTable t=lTable(m);
        t.getColumnModel().getColumn(3).setCellRenderer(statusRenderer());
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,340));

        DCard c=card(new BorderLayout(0,12));
        c.add(sp,BorderLayout.CENTER);

        final JComboBox<String> cbSt=lCombo(new String[]{"Shortlisted","Interview","Selected","Rejected"});
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));bp.setOpaque(false);
        bp.add(txt("Set status:",F_SMALL,LMUT));bp.add(cbSt);
        JButton updB=smallBtn("Update Status",LBLUE);
        JButton offB=smallBtn("Send Offer",GREEN);
        JButton viewB=smallBtn("View Student Profile",LBLUE);
        bp.add(updB);bp.add(offB);bp.add(viewB);
        JLabel hint=txt("Tip: double-click a row to view the student's full profile",F_SMALL,LMUT);
        bp.add(hint);
        c.add(bp,BorderLayout.SOUTH);

        t.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){
                    int r=t.getSelectedRow();
                    if(r>=0){ IcUser s=userById(shown.get(r).studentId); if(s!=null) showStudentProfileDialog(s); }
                }
            }
        });
        viewB.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Please select an application row first!");return; }
            IcUser s=userById(shown.get(r).studentId);
            if(s!=null) showStudentProfileDialog(s);
        });
        updB.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Please select an application row first!");return; }
            IcApp a=shown.get(r);
            IcJob j=jobById(a.jobId);
            String ns=(String)cbSt.getSelectedItem();
            a.status=ns;dbUpdateApp(a);
            notify(a.studentId,"Application Update",
                "Your application for \""+(j==null?"internship":j.title)+"\" moved to: "+ns+".",
                ns.equals("Rejected")?RED:ns.equals("Selected")?GREEN:LBLUE);
            info("Status updated to: "+ns+"\nStudent has been notified.");
            showPage("companyapps");
        });
        offB.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Please select an application row first!");return; }
            IcApp a=shown.get(r);
            if(!a.status.equals("Selected")){ err("Student must be in 'Selected' status before sending an offer!");return; }
            offerDialog(a);
        });

        main.add(c,gbcRow(y,0));
        return main;
    }
    void offerDialog(final IcApp a){
        final JDialog d=new JDialog(this,"Send Internship Offer",true);
        d.setSize(430,280);d.setLocationRelativeTo(this);
        JPanel p=new JPanel(new GridBagLayout());p.setBackground(APPBG);
        DCard card2=card(new GridBagLayout());
        card2.setBorder(new EmptyBorder(20,24,20,24));
        GridBagConstraints g=new GridBagConstraints();
        g.gridx=0;g.gridy=0;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;
        card2.add(txt("Confirm Offer Details",F_H2,LTXT),g);
        final JTextField od=lField();
        final JTextField ot=lField();
        od.setText(today());ot.setText("11:00 AM");
        g.gridy=1;g.insets=new Insets(12,4,3,4);card2.add(txt("Offer Date",F_SMALL,LMUT),g);
        g.gridy=2;card2.add(od,g);
        g.gridy=3;g.insets=new Insets(8,4,3,4);card2.add(txt("Offer Time",F_SMALL,LMUT),g);
        g.gridy=4;card2.add(ot,g);
        g.gridy=5;g.insets=new Insets(14,4,0,4);
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp.setOpaque(false);
        JButton cc=ghostBtn("Cancel");cc.addActionListener(e->d.dispose());
        JButton ok=primaryBtn("Send Offer");
        ok.addActionListener(e->{
            a.offer="Offered";a.offerDate=od.getText().trim();a.offerTime=ot.getText().trim();
            dbUpdateApp(a);
            IcJob j=jobById(a.jobId);
            notify(a.studentId,"Offer Received!",
                "Congratulations! You received an internship offer for \""+(j==null?"internship":j.title)
                    +"\" on "+a.offerDate+" at "+a.offerTime+".",GREEN);
            info("Offer sent successfully!\nStudent has been notified.");
            d.dispose();showPage("companyapps");
        });
        bp.add(cc);bp.add(ok);
        card2.add(bp,g);
        p.add(card2,new GridBagConstraints());
        d.add(p);
        d.setVisible(true);
    }

    /* ================= STUDENT FULL PROFILE DIALOG ================= */
    void showStudentProfileDialog(IcUser s){
        final JDialog d=new JDialog(this,"Student Profile - "+s.name,true);
        d.setSize(640,700);d.setLocationRelativeTo(this);
        JPanel root=new JPanel(new BorderLayout());
        root.setBackground(APPBG);

        JPanel head=new JPanel(new BorderLayout(14,0));
        head.setBackground(APPBG);head.setBorder(new EmptyBorder(16,20,12,20));
        head.add(avatar(s,64),BorderLayout.WEST);
        JPanel hb=boxY();
        hb.add(txt(s.name,new Font("Segoe UI",Font.BOLD,20),LTXT));
        hb.add(txt(s.email+"  |  "+s.phone,F_BODY,LMUT));
        hb.add(Box.createVerticalStrut(6));
        JPanel chips=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));chips.setOpaque(false);
        chips.add(chip("STUDENT",LBLUE,Color.WHITE));
        if(!s.university.isEmpty()) chips.add(softChip(s.university));
        if(!s.dept.isEmpty()) chips.add(softChip(s.dept));
        if(!s.cgpa.isEmpty()) chips.add(softChip("CGPA "+s.cgpa));
        chips.add(softChip("Profile "+profilePct(s)+"%"));
        hb.add(chips);
        head.add(hb,BorderLayout.CENTER);
        root.add(head,BorderLayout.NORTH);

        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(4,20,20,20));
        int y=0;

        DCard ac=card(new BorderLayout(0,10));
        ac.add(secHead("Academic Information"),BorderLayout.NORTH);
        JPanel ag=new JPanel(new GridLayout(0,2,16,8));ag.setOpaque(false);
        ag.add(kv("University",s.university));ag.add(kv("Department",s.dept));
        ag.add(kv("Student ID",s.studentId));ag.add(kv("Session",s.sess));
        ag.add(kv("Current Year",s.currentYear));ag.add(kv("Current Semester",s.currentSemester));
        ag.add(kv("CGPA",s.cgpa));ag.add(kv("Expected Graduation",s.expectedGrad));
        ag.add(kv("Country",s.country));ag.add(kv("Phone",s.phone));
        ac.add(ag,BorderLayout.CENTER);
        JPanel dg=boxY();
        dg.add(Box.createVerticalStrut(8));
        dg.add(kv("Degree Summary",s.degreeSummary));
        dg.add(Box.createVerticalStrut(6));
        dg.add(kv("HSC",s.hsc));
        dg.add(Box.createVerticalStrut(6));
        dg.add(kv("SSC",s.ssc));
        ac.add(dg,BorderLayout.SOUTH);
        main.add(ac,gbcRow(y++,14));

        DCard kc=card(new BorderLayout(0,10));
        kc.add(secHead("Skills"),BorderLayout.NORTH);
        JPanel sk=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));sk.setOpaque(false);
        if(s.skills.trim().isEmpty()) sk.add(txt("-",F_BODY,LMUT));
        else for(String x:s.skills.split(",")){ String t=x.trim();if(!t.isEmpty()) sk.add(softChip(t)); }
        kc.add(sk,BorderLayout.CENTER);
        main.add(kc,gbcRow(y++,14));

        DCard lc=card(new BorderLayout(0,10));
        lc.add(secHead("Links, CV & Documents  (click Open)"),BorderLayout.NORTH);
        JPanel lg=new JPanel(new GridLayout(0,2,16,8));lg.setOpaque(false);
        lg.add(linkRow("GitHub",s.github,()->browse(s.github)));
        lg.add(linkRow("LinkedIn",s.linkedin,()->browse(s.linkedin)));
        lg.add(linkRow("Portfolio",s.portfolio,()->browse(s.portfolio)));
        lg.add(linkRow("Resume URL",s.resumeUrl,()->browse(s.resumeUrl)));
        lg.add(linkRow("CV File",s.cvPath,()->openFile(s.cvPath)));
        lg.add(linkRow("ID Card",s.idCardPath,()->openFile(s.idCardPath)));
        lc.add(lg,BorderLayout.CENTER);
        main.add(lc,gbcRow(y++,14));

        DCard cc=card(new BorderLayout(0,10));
        cc.add(secHead("Certificates"),BorderLayout.NORTH);
        JPanel cep=boxY();
        if(s.certificates.isEmpty()) cep.add(txt("No certificates.",F_BODY,LMUT));
        else for(String x:s.certificates) cep.add(txt("\u2022  "+x,F_BODY,LTXT));
        cc.add(cep,BorderLayout.CENTER);
        main.add(cc,gbcRow(y,0));

        root.add(wrapScroll(main),BorderLayout.CENTER);
        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,10));
        foot.setOpaque(false);
        JButton cb=primaryBtn("Close");
        cb.addActionListener(e->d.dispose());
        foot.add(cb);
        root.add(foot,BorderLayout.SOUTH);
        d.add(root);
        d.setVisible(true);
    }

    /* ================= COMPANY : EVALUATION REPORT ================= */
    JComponent pageReport(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Intern Evaluation Report","Rate your interns and keep evaluation records"),gbcRow(y++,16));

        DCard card2=card(new BorderLayout(0,12));
        JPanel form=boxY();
        final JComboBox<String> cD=lCombo(DEPTS);
        final JTextField fI=lField();
        final JSpinner spT=lSpinner(85),spC=lSpinner(85),spM=lSpinner(80),spO=lSpinner(85);
        final JTextArea fCm=lArea(3);
        form.add(row2(fg("Department",cD),fg("Intern Name",fI)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Technical Score (0-100)",spT),fg("Communication Score (0-100)",spC)));
        form.add(Box.createVerticalStrut(10));
        form.add(row2(fg("Teamwork Score (0-100)",spM),fg("Overall Score (0-100)",spO)));
        form.add(Box.createVerticalStrut(10));
        form.add(fg("Comments",fCm));
        card2.add(form,BorderLayout.CENTER);

        JButton add=primaryBtn("SAVE REPORT");
        add.addActionListener(e->{
            if(fI.getText().trim().isEmpty()){ err("Intern name is required!");return; }
            IcRep r=new IcRep();
            r.id=seqRep++;r.companyId=session.id;
            r.dept=(String)cD.getSelectedItem();
            r.intern=fI.getText().trim();
            r.tech=(Integer)spT.getValue();r.comm=(Integer)spC.getValue();
            r.team=(Integer)spM.getValue();r.overall=(Integer)spO.getValue();
            r.comments=fCm.getText().trim();r.date=today();
            reps.add(r);dbInsertReport(r);
            info("Report saved successfully!");
            showPage("report");
        });
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));bp.setOpaque(false);bp.add(add);
        card2.add(bp,BorderLayout.SOUTH);
        main.add(card2,gbcRow(y++,16));

        DefaultTableModel m=model(new Object[]{"ID","Department","Intern","Tech","Comm","Team","Overall","Date","Comments"});
        for(IcRep r:reps){
            if(r.companyId!=session.id) continue;
            m.addRow(new Object[]{r.id,r.dept,r.intern,r.tech,r.comm,r.team,r.overall,r.date,r.comments});
        }
        JTable t=lTable(m);
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,240));
        DCard tc=card(new BorderLayout(0,10));
        tc.add(secHead("My Reports"),BorderLayout.NORTH);
        tc.add(sp,BorderLayout.CENTER);
        main.add(tc,gbcRow(y,0));
        return main;
    }

    /* ================= ADMIN : USERS ================= */
    JComponent pageAdminUsers(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Manage Users","All students, companies and admins stored in MySQL"),gbcRow(y++,16));

        final DefaultTableModel m=model(new Object[]{"ID","Name","Email","Role","Details","Phone"});
        final List<IcUser> rows=new ArrayList<>();
        for(IcUser u:users){
            String det=u.role.equals("STUDENT")?u.university+(u.dept.isEmpty()?"":" / "+u.dept)
                :u.role.equals("COMPANY")?u.industry+" / "+u.location:u.desig;
            m.addRow(new Object[]{u.id,u.name,u.email,u.role,det,u.phone});
            rows.add(u);
        }
        JTable t=lTable(m);
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,340));
        DCard c=card(new BorderLayout(0,12));
        c.add(sp,BorderLayout.CENTER);
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp.setOpaque(false);
        JButton rf=ghostBtn("Refresh");rf.addActionListener(e->showPage("adminusers"));
        JButton del=smallBtn("Delete Selected",RED);
        del.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Select a user row first!");return; }
            IcUser u=rows.get(r);
            if(u.id==session.id){ err("You cannot delete your own account!");return; }
            int ok=JOptionPane.showConfirmDialog(this,"Delete \""+u.name+"\" and all related data?","Confirm",JOptionPane.YES_NO_OPTION);
            if(ok==JOptionPane.YES_OPTION){
                users.remove(u);dbDeleteUser(u.id);
                apps.removeIf(a->a.studentId==u.id);
                jobs.removeIf(j->j.companyId==u.id);
                notifs.removeIf(n->n.userId==u.id);
                reps.removeIf(x->x.companyId==u.id);
                info("User deleted.");showPage("adminusers");
            }
        });
        bp.add(del);bp.add(rf);
        c.add(bp,BorderLayout.SOUTH);
        main.add(c,gbcRow(y,0));
        return main;
    }

    /* ================= ADMIN : JOBS ================= */
    JComponent pageAdminJobs(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("Manage Internships","All internship posts stored in MySQL"),gbcRow(y++,16));

        final DefaultTableModel m=model(new Object[]{"ID","Title","Company","Type","Paid","Department","Deadline"});
        final List<IcJob> rows=new ArrayList<>();
        for(IcJob j:jobs){
            m.addRow(new Object[]{j.id,j.title,companyOf(j),j.type,j.paid,j.dept,j.deadline});
            rows.add(j);
        }
        JTable t=lTable(m);
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,340));
        DCard c=card(new BorderLayout(0,12));
        c.add(sp,BorderLayout.CENTER);
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp.setOpaque(false);
        JButton rf=ghostBtn("Refresh");rf.addActionListener(e->showPage("adminjobs"));
        JButton del=smallBtn("Delete Selected",RED);
        del.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Select a job row first!");return; }
            IcJob j=rows.get(r);
            int ok=JOptionPane.showConfirmDialog(this,"Delete \""+j.title+"\" and its applications?","Confirm",JOptionPane.YES_NO_OPTION);
            if(ok==JOptionPane.YES_OPTION){
                jobs.remove(j);dbDeleteJob(j.id);
                apps.removeIf(a->a.jobId==j.id);
                info("Internship deleted.");showPage("adminjobs");
            }
        });
        bp.add(del);bp.add(rf);
        c.add(bp,BorderLayout.SOUTH);
        main.add(c,gbcRow(y,0));
        return main;
    }

    /* ================= ADMIN : REPORTS ================= */
    JComponent pageAdminReports(){
        JPanel main=new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20,24,24,24));
        int y=0;
        main.add(bannerCard("All Evaluation Reports","Every intern evaluation stored in MySQL"),gbcRow(y++,16));

        DefaultTableModel m=model(new Object[]{"ID","Company","Department","Intern","Tech","Comm","Team","Overall","Date","Comments"});
        final List<IcRep> rows=new ArrayList<>();
        for(IcRep r:reps){
            IcUser cu=userById(r.companyId);
            m.addRow(new Object[]{r.id,cu==null?"-":cu.name,r.dept,r.intern,
                r.tech,r.comm,r.team,r.overall,r.date,r.comments});
            rows.add(r);
        }
        JTable t=lTable(m);
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(LLNE));
        sp.getViewport().setBackground(CARD);
        sp.setPreferredSize(new Dimension(100,340));
        DCard c=card(new BorderLayout(0,12));
        c.add(sp,BorderLayout.CENTER);
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));bp.setOpaque(false);
        JButton del=smallBtn("Delete Selected",RED);
        del.addActionListener(e->{
            int r=t.getSelectedRow();
            if(r<0){ err("Select a report row first!");return; }
            IcRep rep=rows.get(r);
            int ok=JOptionPane.showConfirmDialog(this,"Delete this report?","Confirm",JOptionPane.YES_NO_OPTION);
            if(ok==JOptionPane.YES_OPTION){
                reps.remove(rep);dbDeleteReport(rep.id);
                showPage("adminreports");
            }
        });
        bp.add(del);
        c.add(bp,BorderLayout.SOUTH);
        main.add(c,gbcRow(y,0));
        return main;
    }

    /* ================= MAIN ================= */
    public InternConnect(){
        super("InternConnect - Internship Based Job Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250,780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(APPBG);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pageHolder,BorderLayout.CENTER);
        addWindowListener(new WindowAdapter(){
            public void windowClosing(WindowEvent e){
                try{ if(con!=null&&!con.isClosed()) con.close(); }catch(Exception ex){}
            }
        });
        renderKey("welcome");
    }

    public static void main(String[] args){
        try{ UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch(Exception ignore){}

        boolean dbOk=false;
        String dbErr="";
        while(!dbOk){
            try{
                dbConnect();
                dbOk=true;
            }catch(Exception ex){
                dbErr=ex.getMessage();
                if(dbErr==null) dbErr=ex.toString();
                int c=JOptionPane.showConfirmDialog(null,
                    "MySQL e connect kora JACCHE NA!\n\n"
                    +"Reason: "+dbErr+"\n\n"
                    +"FIX:\n"
                    +"1) XAMPP Control Panel khulun\n"
                    +"2) MySQL er [Start] chapun (green 'Running' hobe)\n"
                    +"3) Tarpor nicher 'Yes' chapun - app nije connect hobe\n\n"
                    +"'No' chaple app cholbe, kintu data SAVE hobe NA!",
                    "Database Not Connected",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                if(c!=JOptionPane.YES_OPTION) break;
            }
        }
        if(dbOk){
            dbLoad();
            if(users.isEmpty()){
                exec("DELETE FROM notifications");
                exec("DELETE FROM applications");
                exec("DELETE FROM reports");
                exec("DELETE FROM jobs");
                exec("DELETE FROM users");
                seedData();
                persistAll();
            }
        } else {
            seedData();
        }
        SwingUtilities.invokeLater(new Runnable(){
            @Override
            public void run(){ new InternConnect().setVisible(true); }
        });
    }
}