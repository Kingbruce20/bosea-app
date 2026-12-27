package com.michael.bosea;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public final class LoanStore implements AutoCloseable {
    private final Connection db;
    public record Payment(long id, long loanId, String borrower, long amount, LocalDate date) {}
    public LoanStore(String url) throws SQLException {
        db = DriverManager.getConnection(url);
        try (Statement s = db.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("PRAGMA busy_timeout=5000");
            s.execute("CREATE TABLE IF NOT EXISTS loans(id INTEGER PRIMARY KEY, borrower TEXT NOT NULL, lender TEXT NOT NULL, purpose TEXT NOT NULL, principal INTEGER NOT NULL CHECK(principal>0), fee INTEGER NOT NULL CHECK(fee>=0), due TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS payments(id INTEGER PRIMARY KEY, loan_id INTEGER NOT NULL REFERENCES loans(id), amount INTEGER NOT NULL CHECK(amount>0), date TEXT NOT NULL)");
            s.execute("CREATE TRIGGER IF NOT EXISTS no_overpayment BEFORE INSERT ON payments WHEN NEW.amount > (SELECT principal+fee FROM loans WHERE id=NEW.loan_id) - COALESCE((SELECT SUM(amount) FROM payments WHERE loan_id=NEW.loan_id),0) BEGIN SELECT RAISE(ABORT,'Payment exceeds remaining balance'); END");
        }
    }
    public long create(String borrower,String lender,String purpose,long principal,long fee,LocalDate due) throws SQLException {
        Loan.validate(borrower,lender,purpose,principal,fee,due);
        try(PreparedStatement p=db.prepareStatement("INSERT INTO loans(borrower,lender,purpose,principal,fee,due) VALUES(?,?,?,?,?,?)")){
            p.setString(1,borrower.strip()); p.setString(2,lender.strip()); p.setString(3,purpose.strip()); p.setLong(4,principal); p.setLong(5,fee); p.setString(6,due.toString()); p.executeUpdate();
        }
        try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT last_insert_rowid()")) { r.next(); return r.getLong(1); }
    }
    public List<Loan> loans() throws SQLException {
        List<Loan> result=new ArrayList<>();
        try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT l.*, COALESCE((SELECT SUM(amount) FROM payments WHERE loan_id=l.id),0) AS paid FROM loans l ORDER BY id DESC")){
            while(r.next()) result.add(new Loan(r.getLong("id"),r.getString("borrower"),r.getString("lender"),r.getString("purpose"),r.getLong("principal"),r.getLong("fee"),LocalDate.parse(r.getString("due")),r.getLong("paid")));
        } return result;
    }
    public void pay(long id,long cents,LocalDate date) throws SQLException {
        if(cents<=0 || date==null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Enter a positive payment and a date no later than today.");
        Loan l=loans().stream().filter(x->x.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Loan not found."));
        if(cents>l.balance()) throw new IllegalArgumentException("Payment exceeds remaining balance.");
        try(PreparedStatement p=db.prepareStatement("INSERT INTO payments(loan_id,amount,date) VALUES(?,?,?)")){
            p.setLong(1,id); p.setLong(2,cents); p.setString(3,date.toString()); p.executeUpdate();
        }
    }
    public List<Payment> payments() throws SQLException {
        List<Payment> result=new ArrayList<>();
        try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT p.*,l.borrower FROM payments p JOIN loans l ON l.id=p.loan_id ORDER BY date DESC,p.id DESC")){
            while(r.next()) result.add(new Payment(r.getLong("id"),r.getLong("loan_id"),r.getString("borrower"),r.getLong("amount"),LocalDate.parse(r.getString("date"))));
        } return result;
    }
    public void seedIfEmpty() throws SQLException {
        if(!loans().isEmpty()) return;
        LocalDate now=LocalDate.now();
        long a=create("Avery Brooks","Jordan Ellis","Education",240000,12000,now.plusDays(24)); pay(a,90000,now.minusDays(5));
        long b=create("Morgan Lee","Casey Reed","Equipment",180000,9000,now.plusDays(12)); pay(b,65000,now.minusDays(8));
        long c=create("Riley Chen","Jordan Ellis","Emergency",85000,2500,now.minusDays(6)); pay(c,25000,now.minusDays(14));
        long d=create("Taylor Mills","Drew Parker","Travel",125000,5000,now.plusDays(40)); pay(d,130000,now.minusDays(1));
        create("Jamie Davis","Casey Reed","Small business",350000,17500,now.plusDays(65));
        long e=create("Sam Rivera","Drew Parker","Home improvement",150000,7500,now.plusDays(34)); pay(e,50000,now.minusDays(3));
    }
    @Override public void close() throws SQLException {db.close();}
}
