package com.uca.entity;

public class Arret {
    
    private int noligne;
    private int rang;
    private String ville;
    private float chrono;

    public Arret( int noligne, int rang, String ville, float chrono ) {
        this.noligne = noligne;
        this.rang = rang;
        this.ville = ville;
        this.chrono = chrono;
    }

    public int getNoLigne() {
        return this.noligne;
    }

    public float getChrono() {
        return this.chrono;
    }

    public int getRang() {
        return this.rang;
    }

    public String getVille() {
        return this.ville;
    }
}
