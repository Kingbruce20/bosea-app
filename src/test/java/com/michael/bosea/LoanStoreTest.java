package com.michael.bosea;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
class LoanStoreTest {
 @Test void exactCents(){assertEquals(12345,Loan.cents("123.45"));assertThrows(IllegalArgumentException.class,()->Loan.cents("1.001"));assertThrows(IllegalArgumentException.class,()->Loan.cents("-1"));}
 @Test void lifecycle() throws Exception {try(LoanStore db=new LoanStore("jdbc:sqlite::memory:")){long id=db.create("A","B","Test",10000,500,LocalDate.now().minusDays(1));assertEquals("Overdue",db.loans().get(0).status(LocalDate.now()));db.pay(id,5000,LocalDate.now());assertEquals(5500,db.loans().get(0).balance());assertThrows(IllegalArgumentException.class,()->db.pay(id,5501,LocalDate.now()));assertThrows(IllegalArgumentException.class,()->db.pay(id,0,LocalDate.now()));db.pay(id,5500,LocalDate.now());assertEquals("Paid",db.loans().get(0).status(LocalDate.now()));assertEquals(2,db.payments().size());}}
 @Test void invalidLoan() throws Exception {try(LoanStore db=new LoanStore("jdbc:sqlite::memory:")){assertThrows(IllegalArgumentException.class,()->db.create("A","a","Test",100,0,LocalDate.now()));assertThrows(IllegalArgumentException.class,()->db.create("A","B","Test",0,0,LocalDate.now()));}}
 @Test void seed(){assertDoesNotThrow(()->{try(LoanStore db=new LoanStore("jdbc:sqlite::memory:")){db.seedIfEmpty();db.seedIfEmpty();assertEquals(6,db.loans().size());assertEquals(5,db.payments().size());}});}
 @Test void persistence() throws Exception {java.nio.file.Path path=java.nio.file.Files.createTempFile("bosea-test",".db");try{try(LoanStore db=new LoanStore("jdbc:sqlite:"+path)){db.create("A","B","Test",900,0,LocalDate.now());}try(LoanStore db=new LoanStore("jdbc:sqlite:"+path)){assertEquals(900,db.loans().get(0).balance());}}finally{java.nio.file.Files.deleteIfExists(path);}}
}
