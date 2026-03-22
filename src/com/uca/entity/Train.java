package com.uca.entity;

public class Train {

    private int notrain;
    private String type;

    public Train(int notrain, String type) {
        this.notrain = notrain;
        this.type = type;
    }

    public int getNoTrain() {
        return this.notrain;
    }

    public String getType() {
        return this.type;
    }
}
