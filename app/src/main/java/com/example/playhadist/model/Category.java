package com.example.playhadist.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Category implements Serializable {
    private int id;
    
    @SerializedName("nama_kitab")
    private String name;
    
    @SerializedName("table_name")
    private String tableName; // Will be mapped from JSON provided by PHP

    public Category(int id, String name, String tableName) {
        this.id = id;
        this.name = name;
        this.tableName = tableName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
}
