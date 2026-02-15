


/*
    Rakennuspalikka Huffman-puulle.
    HuffmanPuu luo ja yhdistää näitä solmuja käyttäen prioriteettijonoa.
    Pitää sisällään merkin, sen esiintymiskertojen määrän, sekä viittaukset vasempaan ja oikeaan lapseen.
*/


public class HuffmanSolmu implements Comparable<HuffmanSolmu> {
    Character merkki;                               // Merkki, joka tallennetaan lehtisolmuun
    int esiintyvyys;                                // Merkin esiintymiskertojen määrä
    HuffmanSolmu vasen;                             // Viittaus vasempaan lapseen
    HuffmanSolmu oikea;                             // Viittaus oikeaan lapseen

    public HuffmanSolmu(char merkki, int esiintyvyys) {
        this.merkki = merkki;
        this.esiintyvyys = esiintyvyys;
    }

    public HuffmanSolmu(HuffmanSolmu vasen, HuffmanSolmu oikea) {
        this.merkki = null;                                         // Sisäsolmussa ei ole merkkiä
        this.vasen = vasen;
        this.oikea = oikea;
        this.esiintyvyys = vasen.esiintyvyys + oikea.esiintyvyys;
    }

    public Character getMerkki() {
        return merkki;
    }

    public boolean isLeaf() {                                       // boolean metodi, 
        return vasen == null && oikea == null;                      // Lehtisolmu tunnistetaan siitä, että sillä on merkki
    }
    @Override                                                       // Vertaa solmuja esiintymiskertojen määrän perusteella, jotta PriorityQueue osaa järjestää ne
    public int compareTo(HuffmanSolmu toinen) {
        return this.esiintyvyys - toinen.esiintyvyys;               // Palauttaa esiintymiskertojen määrän erotuksen, joka määrittää järjestyksen
    }
}
