package com.uca.entity;

public class Depart {
    private int noligne;
    private float heure;
    private int notrain;

    public Depart( int noligne, float heure, int notrain ) {
        this.noligne = noligne;
        this.heure = heure;
        this.notrain = notrain;
    }

    public int getNoligne() {
        return this.noligne;
    }

    public float getHeure() {
        return this.heure;
    }

    public int getNotrain() {
        return this.notrain;
    }
}
