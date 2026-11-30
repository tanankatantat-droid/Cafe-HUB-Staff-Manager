package com.cafehub.staff;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db; LinearLayout root, body; TextView header; boolean tamil=false;
    int ink=Color.rgb(23,16,39), yellow=Color.rgb(255,204,0);
    @Override public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); getWindow().setStatusBarColor(ink); getWindow().setNavigationBarColor(ink); if(!getPreferences(0).getBoolean("setup",false)) setupScreen(); else loginScreen();}
    String today(){return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());}
    String money(double n){return "₹"+String.format(Locale.US,"%.2f",n);}
    void base(String title){root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xFFFFFDF7); ScrollView sc=new ScrollView(this); body=new LinearLayout(this);body.setPadding(18,16,18,24);body.setOrientation(1);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
        TextView bar=new TextView(this);bar.setText("  CAFE HUB   •   "+title);bar.setTextColor(Color.WHITE);bar.setTextSize(19);bar.setTypeface(null,Typeface.BOLD);bar.setPadding(16,18,12,18);bar.setBackgroundColor(ink);root.addView(bar);}
    TextView text(String s,int size,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(ink);if(bold)t.setTypeface(null,Typeface.BOLD);t.setPadding(2,8,2,8);body.addView(t);return t;}
    EditText field(String hint, boolean number){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);if(number)e.setInputType(8194);body.addView(e);return e;}
    Button btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(ink);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(yellow));body.addView(b);b.setOnClickListener(v->r.run());return b;}
    void setupScreen(){base("Admin setup");text("முதல் முறை அமைப்பு / First-time setup",22,true);text("உங்களுக்கான Admin login உருவாக்குங்கள். இந்த விவரங்களை பாதுகாப்பாக வைத்துக்கொள்ளுங்கள்.",15,false);
        EditText u=field("Admin username",false),p=field("Create password (min 4 characters)",false);p.setInputType(129);
        btn("Create Admin Account",()->{String us=u.getText().toString().trim(),pw=p.getText().toString();if(us.isEmpty()||pw.length()<4){msg("Enter username and password (at least 4 characters).");return;}getPreferences(0).edit().putBoolean("setup",true).putString("user",us).putString("hash",hash(pw)).apply();for(int i=1;i<=3;i++)db.exec("INSERT INTO employees(name,rate) VALUES('Employee "+i+"',0)");home();});}
    void loginScreen(){base("Admin login");text("Admin Login",24,true);EditText u=field("Username",false),p=field("Password",false);p.setInputType(129);btn("Login",()->{if(u.getText().toString().equals(getPreferences(0).getString("user",""))&&hash(p.getText().toString()).equals(getPreferences(0).getString("hash",""))){home();}else msg("Incorrect username or password.");});}
    String hash(String s){try{byte[] a=MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));StringBuilder x=new StringBuilder();for(byte b:a)x.append(String.format("%02x",b));return x.toString();}catch(Exception e){return s;}}
    void home(){base("Dashboard");text("வணக்கம்! / Welcome, Admin",22,true);text("Today: "+today(),15,false);
        Cursor c=db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM attendance WHERE day=? AND status!='Absent'",new String[]{today()});c.moveToFirst();int present=c.getInt(0);c.close();
        double due=db.sum("SELECT COALESCE(SUM(a.earned),0)-COALESCE((SELECT SUM(amount) FROM payments),0) FROM attendance a","");
        text("Today's present staff: "+present,18,true);text("Overall pending salary: "+money(Math.max(0,due)),18,true);
        btn("Attendance – வருகைப் பதிவு",()->attendance());btn("Employees & Daily Salary",()->employees());btn("Salary Payments – சம்பளம் கொடுத்தது",()->payment());btn("Reports – கணக்கு அறிக்கை",()->reports());
        btn(tamil?"English":"தமிழ்",()->{tamil=!tamil;home();});btn("Change Admin Password",()->changePassword());btn("Logout",()->loginScreen());}
    void attendance(){base("Attendance");text("Select employee and mark today's attendance",18,true);Cursor c=db.getReadableDatabase().rawQuery("SELECT id,name,rate FROM employees ORDER BY id",null);while(c.moveToNext()){final int id=c.getInt(0);String name=c.getString(1);double rate=c.getDouble(2);text(name+"  •  Full day: "+money(rate)+"  •  Half day: "+money(rate/2),16,true);btn("Mark Full Day",()->mark(id,"Full Day",rate));btn("Mark Half Day",()->mark(id,"Half Day",rate/2));btn("Mark Absent",()->mark(id,"Absent",0));}c.close();btn("Back",()->home());}
    void mark(int id,String status,double earned){db.exec("INSERT OR REPLACE INTO attendance(emp_id,day,status,earned) VALUES("+id+",'"+today()+"','"+status+"',"+earned+")");msg("Attendance saved.");}
    void employees(){base("Employees");text("Employee list and daily full-day rate",19,true);Cursor c=db.getReadableDatabase().rawQuery("SELECT id,name,rate FROM employees ORDER BY id",null);while(c.moveToNext()){int id=c.getInt(0);String name=c.getString(1);double rate=c.getDouble(2);text(name+"  •  Full day "+money(rate)+"  •  Half day "+money(rate/2),16,true);btn("Edit name / salary",()->editEmployee(id,name,rate));}c.close();btn("Add employee",()->editEmployee(0,"",0));btn("Back",()->home());}
    void editEmployee(int id,String old,double rate){LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText n=new EditText(this);n.setHint("Employee name");n.setText(old);EditText r=new EditText(this);r.setHint("Full-day salary in ₹");r.setInputType(8194);r.setText(rate==0?"":String.valueOf(rate));l.addView(n);l.addView(r);new AlertDialog.Builder(this).setTitle("Employee details").setView(l).setPositiveButton("Save",(d,w)->{String name=n.getText().toString().trim();try{double val=Double.parseDouble(r.getText().toString());if(name.isEmpty()||val<0)throw new Exception();if(id==0)db.exec("INSERT INTO employees(name,rate) VALUES('"+esc(name)+"',"+val+")");else db.exec("UPDATE employees SET name='"+esc(name)+"',rate="+val+" WHERE id="+id);employees();}catch(Exception e){msg("Enter a valid name and salary.");}}).setNegativeButton("Cancel",null).show();}
    void payment(){base("Salary payment");text("Record salary paid to an employee",18,true);Cursor c=db.getReadableDatabase().rawQuery("SELECT id,name FROM employees ORDER BY id",null);while(c.moveToNext()){int id=c.getInt(0);String name=c.getString(1);btn(name+" – Add payment",()->paymentDialog(id,name));}c.close();btn("Back",()->home());}
    void paymentDialog(int id,String name){EditText a=new EditText(this);a.setHint("Amount paid (₹)");a.setInputType(8194);new AlertDialog.Builder(this).setTitle("Payment: "+name).setView(a).setPositiveButton("Save",(d,w)->{try{double v=Double.parseDouble(a.getText().toString());if(v<=0)throw new Exception();db.exec("INSERT INTO payments(emp_id,day,amount) VALUES("+id+",'"+today()+"',"+v+")");msg("Payment saved.");}catch(Exception e){msg("Enter a valid amount.");}}).setNegativeButton("Cancel",null).show();}
    void reports(){base("Salary report");text("Employee-wise earned, paid and pending",19,true);Cursor c=db.getReadableDatabase().rawQuery("SELECT e.id,e.name,COALESCE((SELECT SUM(earned) FROM attendance WHERE emp_id=e.id),0),COALESCE((SELECT SUM(amount) FROM payments WHERE emp_id=e.id),0) FROM employees e ORDER BY e.id",null);
        while(c.moveToNext()){int id=c.getInt(0);String name=c.getString(1);double earned=c.getDouble(2),paid=c.getDouble(3);text(name,18,true);text("Earned: "+money(earned)+"   Paid: "+money(paid)+"   Pending: "+money(earned-paid),15,false);}
        c.close();text("Attendance history",18,true);Cursor a=db.getReadableDatabase().rawQuery("SELECT e.name,at.day,at.status,at.earned FROM attendance at JOIN employees e ON e.id=at.emp_id ORDER BY at.day DESC LIMIT 60",null);while(a.moveToNext())text(a.getString(0)+" • "+a.getString(1)+" • "+a.getString(2)+" • "+money(a.getDouble(3)),14,false);a.close();
        btn("Back",()->home());}
    void changePassword(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText old=new EditText(this),p=new EditText(this);old.setHint("Current password");old.setInputType(129);p.setHint("New password (min 4)");p.setInputType(129);l.addView(old);l.addView(p);new AlertDialog.Builder(this).setTitle("Change password").setView(l).setPositiveButton("Save",(d,w)->{if(hash(old.getText().toString()).equals(getPreferences(0).getString("hash",""))&&p.getText().length()>=4){getPreferences(0).edit().putString("hash",hash(p.getText().toString())).apply();msg("Password changed.");}else msg("Current password incorrect or new password too short.");}).setNegativeButton("Cancel",null).show();}
    void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    String esc(String s){return s.replace("'","''");}
    class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"cafehub.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE employees(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,rate REAL NOT NULL DEFAULT 0)");d.execSQL("CREATE TABLE attendance(emp_id INTEGER,day TEXT,status TEXT,earned REAL,PRIMARY KEY(emp_id,day))");d.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT,emp_id INTEGER,day TEXT,amount REAL)");}
        public void onUpgrade(SQLiteDatabase d,int o,int n){}
        void exec(String s){getWritableDatabase().execSQL(s);}
        double sum(String q,String arg){Cursor c=getReadableDatabase().rawQuery(q,null);double v=0;if(c.moveToFirst())v=c.getDouble(0);c.close();return v;}
    }
}
