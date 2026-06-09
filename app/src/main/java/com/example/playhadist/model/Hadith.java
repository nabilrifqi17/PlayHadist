package com.example.playhadist.model;

import androidx.room.Entity;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

@Entity(tableName = "hadiths", primaryKeys = {"id", "id_kitab"})
public class Hadith implements Serializable {
    private int id; // ID dari tabel MySQL masing-masing kitab
    
    private String arab;
    
    @SerializedName(value = "indo", alternate = {"terjemah", "terjemahan"})
    private String indo;
    
    @SerializedName("latin")
    private String latin;
    
    @SerializedName("Bab")
    private String bab;

    @SerializedName("kitab")
    private String kitabName;
    
    private int id_kitab;
    private int id_bab;

    public Hadith() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getArab() { return arab; }
    public void setArab(String arab) { this.arab = arab; }
    public String getIndo() { return indo; }
    public void setIndo(String indo) { this.indo = indo; }
    public String getLatin() { return latin; }
    public void setLatin(String latin) { this.latin = latin; }
    public String getBab() { return bab; }
    public void setBab(String bab) { this.bab = bab; }
    public String getKitabName() { return kitabName; }
    public void setKitabName(String kitabName) { this.kitabName = kitabName; }
    public int getId_kitab() { return id_kitab; }
    public void setId_kitab(int id_kitab) { this.id_kitab = id_kitab; }
    public int getId_bab() { return id_bab; }
    public void setId_bab(int id_bab) { this.id_bab = id_bab; }
}
