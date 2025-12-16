package com.library.entity;

import java.util.Date;

public class Borrow {
    private int id;
    private int userId;
    private int bookId;
    private String bookTitle;
    private double deposit;  // 从book表关联的押金
    private Date borrowTime;
    private Date dueTime;
    private Date returnTime;
    private String status;  // 借阅中、已归还、已逾期、已丢失
    private int renewCount;
    private Date renewTime;
    private String userName;

    private Date reserveTime;      // 预约时间
    private String recordType;     // 记录类型：借阅/预约

    // 构造函数、getter、setter...
    public Date getReserveTime() { return reserveTime; }
    public void setReserveTime(Date reserveTime) { this.reserveTime = reserveTime; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public double getDeposit() { return deposit; }
    public void setDeposit(double deposit) { this.deposit = deposit; }

    public Date getBorrowTime() { return borrowTime; }
    public void setBorrowTime(Date borrowTime) { this.borrowTime = borrowTime; }

    public Date getDueTime() { return dueTime; }
    public void setDueTime(Date dueTime) { this.dueTime = dueTime; }

    public Date getReturnTime() { return returnTime; }
    public void setReturnTime(Date returnTime) { this.returnTime = returnTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getRenewCount() { return renewCount; }
    public void setRenewCount(int renewCount) { this.renewCount = renewCount; }

    public Date getRenewTime() { return renewTime; }
    public void setRenewTime(Date renewTime) { this.renewTime = renewTime; }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}