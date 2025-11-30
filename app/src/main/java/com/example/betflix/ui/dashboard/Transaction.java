package com.example.betflix.ui.dashboard;

public class Transaction {
    public enum Type { WIN, LOSS, SOLD, QUIZ, WAGER, QUIT, WELFARE, BROKE }
    public int id;
    public int amount;
    public Type type;
    public String source;
    public String category;
    public int newBal;
    public long timestamp;
    public String wagers;

    public Transaction(Type type) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    public Transaction(Transaction data) {
        this.id = data.id;
        this.amount = data.amount;
        this.type = data.type;
        this.source = data.source;
        this.category = data.category;
        this.newBal = data.newBal;
        this.timestamp = data.timestamp;
        this.wagers = data.wagers;
        this.timestamp = System.currentTimeMillis();
    }


    public Transaction setType(Type type) { this.type = type; return this; }
    public Transaction setAmount(int amount) { this.amount = amount; return this; }
    public Transaction setSource(String source) { this.source = source; return this; }
    public Transaction setCategory(String category) { this.category = category; return this; }
    public Transaction setWagers(String wagers) { this.wagers = wagers; return this; }
}