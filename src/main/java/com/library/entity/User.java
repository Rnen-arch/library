package com.library.entity;

import java.util.Date;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;  // "user" 或 "admin"
    private int totalBorrows;      // 总借阅次数
    private int currentBorrows;    // 当前在借数量
    private int totalRenews;       // 总续借次数
    private Date lastLoginTime;    // 最后登录时间
    private double balance;
    // 无参构造
    public User() {}

    // Getter 和 Setter

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getTotalBorrows() {
        return totalBorrows;
    }

    public void setTotalBorrows(int totalBorrows) {
        this.totalBorrows = totalBorrows;
    }

    public int getCurrentBorrows() {
        return currentBorrows;
    }

    public void setCurrentBorrows(int currentBorrows) {
        this.currentBorrows = currentBorrows;
    }

    public int getTotalRenews() {
        return totalRenews;
    }

    public void setTotalRenews(int totalRenews) {
        this.totalRenews = totalRenews;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
}