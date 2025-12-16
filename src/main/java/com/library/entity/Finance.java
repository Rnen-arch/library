package com.library.entity;

import java.util.Date;

public class Finance {
    private int id;           // 对应 finance.id
    private int userId;       // 对应 finance.user_id
    private String type;      // 对应 finance.type (押金/罚金/赔偿)
    private double amount;    // 对应 finance.amount
    private Date createTime;  // 对应 finance.create_time

    // 无参构造
    public Finance() {}

    // Getter和Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}