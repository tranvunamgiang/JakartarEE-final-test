package com.example.jspfinal.entity; // <-- ĐÃ THAY ĐỔI

public class PlayerIndex {
    private int id;
    private String playerName;
    private int playerAge;
    private String indexName;
    private float value;

    // Constructors, Getters, and Setters...
    public PlayerIndex() {}

    public PlayerIndex(int id, String playerName, int playerAge, String indexName, float value) {
        this.id = id;
        this.playerName = playerName;
        this.playerAge = playerAge;
        this.indexName = indexName;
        this.value = value;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlayerAge() {
        return playerAge;
    }

    public void setPlayerAge(int playerAge) {
        this.playerAge = playerAge;
    }

    public String getIndexName() {
        return indexName;
    }

    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }
}