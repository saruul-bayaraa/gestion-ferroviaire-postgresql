package com.uca.entity;

public class Ligne {
    private int noligne;
    private String nom;

    public Ligne(int noligne, String nom) {
        this.noligne = noligne;
        this.nom = nom; 
    }

    public int getNoLigne() {
        return this.noligne;
    }

    public String getNom() {
        return this.nom;
    }
}
