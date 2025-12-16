package com.library.entity;

public class Book {
    private int id;
    private String title;
    private String author;
    private String category;
    private int available;  // 可借数量
    private double deposit;

    public Book() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }

    public double getDeposit() {
        return deposit;
    }

    public void setDeposit(double deposit) {
        this.deposit = deposit;
    }
}