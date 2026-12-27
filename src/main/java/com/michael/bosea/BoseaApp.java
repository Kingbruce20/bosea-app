package com.michael.bosea;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.nio.file.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

public class BoseaApp extends Application {
    private LoanStore store;
    private final TableView<Loan> table = new TableView<>();
    private final TableView<LoanStore.Payment> history = new TableView<>();
    private final TextField search = new TextField();
    private final ComboBox<String> status = new ComboBox<>();
    private final HBox metrics = new HBox(14);
    private final PieChart chart = new PieChart();
    private List<Loan> loans=List.of();
    private static String money(long cents){return String.format(Locale.US,"$%,.2f",cents/100.0);}
    private static Label label(String value,String style){Label l=new Label(value);l.getStyleClass().add(style);return l;}
    private static <T> TableColumn<T,String> column(String name,Function<T,String> getter){
        TableColumn<T,String> c=new TableColumn<>(name);c.setCellValueFactory(v->new ReadOnlyStringWrapper(getter.apply(v.getValue())));return c;
    }
    @Override public void start(Stage stage) throws Exception {
        Path folder=Path.of(System.getProperty("user.home"),".bosea-demo");Files.createDirectories(folder);
        store=new LoanStore("jdbc:sqlite:"+folder.resolve("bosea.db"));store.seedIfEmpty();
        Label title=label("Bosea App","brand");
        VBox side=new VBox(18,title,label("LOAN WORKSPACE","muted"),label("Overview","nav"),label("Michael Ansah","muted"),label("Portfolio Project 03","muted"));
        side.getStyleClass().add("sidebar");side.setPadding(new Insets(26));side.setPrefWidth(200);
        Button create=new Button("+ New loan");create.getStyleClass().add("primary");create.setOnAction(e->newLoan());
        Button pay=new Button("Record payment");pay.setOnAction(e->payment());
        HBox actions=new HBox(10,create,pay);
        VBox heading=new VBox(6,label("Loan management","heading"),label("Educational simulation • fictional borrowers • no real transactions","muted"),actions);
        search.setPromptText("Search borrower, lender or purpose");search.setPrefWidth(300);
        status.setItems(FXCollections.observableArrayList("All","Active","Overdue","Paid"));status.setValue("All");
        search.textProperty().addListener((o,a,b)->filter());status.valueProperty().addListener((o,a,b)->filter());
        table.getColumns().addAll(column("Loan",l->"PL-"+l.id()),column("Borrower",Loan::borrower),column("Lender",Loan::lender),column("Purpose",Loan::purpose),column("Principal",l->money(l.principal())),column("Balance",l->money(l.balance())),column("Due",l->l.due().toString()),column("Status",l->l.status(LocalDate.now())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);table.setPrefHeight(330);
        history.getColumns().addAll(column("Loan",p->"PL-"+p.loanId()),column("Borrower",LoanStore.Payment::borrower),column("Amount",p->money(p.amount())),column("Date",p->p.date().toString()));
        history.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);history.setPrefHeight(260);
        chart.setTitle("Loan status");chart.setLabelsVisible(true);chart.setPrefHeight(225);
        VBox content=new VBox(18,heading,metrics,chart,label("Loan register","section"),new HBox(12,search,status),table,label("Payment history","section"),history);
        content.setPadding(new Insets(26));content.getStyleClass().add("content");
        ScrollPane scroll=new ScrollPane(content);scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        BorderPane root=new BorderPane(scroll);root.setLeft(side);
        Scene scene=new Scene(root,1200,820);scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());
        stage.setTitle("Bosea App | Michael Ansah");stage.setScene(scene);refresh();stage.show();
    }
    private VBox card(String title,String value){VBox v=new VBox(8,label(title,"muted"),label(value,"metric"));v.getStyleClass().add("card");HBox.setHgrow(v,Priority.ALWAYS);v.setMaxWidth(Double.MAX_VALUE);return v;}
    private void refresh() throws SQLException {
        loans=store.loans();filter();history.setItems(FXCollections.observableArrayList(store.payments()));
        metrics.getChildren().setAll(card("Principal issued",money(loans.stream().mapToLong(Loan::principal).sum())),card("Payments received",money(loans.stream().mapToLong(Loan::paid).sum())),card("Outstanding",money(loans.stream().mapToLong(Loan::balance).sum())),card("Overdue loans",String.valueOf(loans.stream().filter(l->l.status(LocalDate.now()).equals("Overdue")).count())));
        chart.setData(FXCollections.observableArrayList(new PieChart.Data("Active",loans.stream().filter(l->l.status(LocalDate.now()).equals("Active")).count()),new PieChart.Data("Overdue",loans.stream().filter(l->l.status(LocalDate.now()).equals("Overdue")).count()),new PieChart.Data("Paid",loans.stream().filter(l->l.status(LocalDate.now()).equals("Paid")).count())));
    }
    private void filter(){String q=search.getText().toLowerCase(Locale.ROOT);table.setItems(FXCollections.observableArrayList(loans.stream().filter(l->(l.borrower()+" "+l.lender()+" "+l.purpose()+" PL-"+l.id()).toLowerCase(Locale.ROOT).contains(q)).filter(l->"All".equals(status.getValue())||l.status(LocalDate.now()).equals(status.getValue())).toList()));}
    private void message(Exception ex){new Alert(Alert.AlertType.ERROR,ex.getMessage(),ButtonType.OK).showAndWait();}
    private Dialog<ButtonType> dialog(String title,GridPane g){Dialog<ButtonType>d=new Dialog<>();d.setTitle(title);d.getDialogPane().setContent(g);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);return d;}
    private GridPane grid(){GridPane g=new GridPane();g.setHgap(12);g.setVgap(12);g.setPadding(new Insets(14));return g;}
    private void newLoan(){
        GridPane g=grid();TextField b=new TextField(),l=new TextField(),p=new TextField(),a=new TextField(),f=new TextField("0");DatePicker due=new DatePicker(LocalDate.now().plusDays(30));
        g.addRow(0,new Label("Fictional borrower"),b);g.addRow(1,new Label("Fictional lender"),l);g.addRow(2,new Label("Purpose"),p);g.addRow(3,new Label("Principal ($)"),a);g.addRow(4,new Label("Fixed fee ($)"),f);g.addRow(5,new Label("Due date"),due);
        Dialog<ButtonType>d=dialog("Create simulated loan",g);
        d.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION,e->{try{store.create(b.getText(),l.getText(),p.getText(),Loan.cents(a.getText()),Loan.cents(f.getText()),due.getValue());refresh();}catch(Exception ex){e.consume();message(ex);}});d.showAndWait();
    }
    private void payment(){
        Loan l=table.getSelectionModel().getSelectedItem();if(l==null){message(new IllegalArgumentException("Select a loan in the register first."));return;}
        if(l.balance()==0){message(new IllegalArgumentException("This loan is already paid."));return;}
        GridPane g=grid();TextField amount=new TextField();DatePicker date=new DatePicker(LocalDate.now());
        g.addRow(0,new Label("Remaining balance"),new Label(money(l.balance())));g.addRow(1,new Label("Payment ($)"),amount);g.addRow(2,new Label("Date"),date);
        Dialog<ButtonType>d=dialog("Record simulated payment",g);
        d.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION,e->{try{store.pay(l.id(),Loan.cents(amount.getText()),date.getValue());refresh();}catch(Exception ex){e.consume();message(ex);}});d.showAndWait();
    }
    @Override public void stop() throws Exception {if(store!=null)store.close();}
    public static void main(String[] args){launch(args);}
}
