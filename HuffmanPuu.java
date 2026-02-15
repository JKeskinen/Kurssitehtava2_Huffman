import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.PriorityQueue;

/*
HuffmanPuu-luokka, joka rakentaa Huffman-puun merkkien esiintymismäärien perusteella ja luo binaarikoodit merkeille. 
Lisäksi luoDotTiedosto-metodi visualisointia varten, joka tuottaa .dot-tiedoston puusta. 
Tämä tiedosto voidaan muuntaa PDF:ksi Graphviz-työkalulla.

Toiminta: Käy läpi merkkien esiintymismäärät ja rakentaa puun käyttäen prioriteettijonoa

Oppaana käytetty: 
https://medium.com/@AlexanderObregon/building-huffman-coding-for-data-compression-in-java-a9e3f239e162
https://www.geeksforgeeks.org/dsa/huffman-decoding/
*/

public class HuffmanPuu {
    public HuffmanSolmu rakennaPuu(Map<Character, Integer> counts) {
        PriorityQueue<HuffmanSolmu> heap = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            heap.add(new HuffmanSolmu(entry.getKey(), entry.getValue()));
        }

        /*
        Käydään solmuja läpi, kunnes jäljellä on vain yksi solmu -> Puun juuri.
        Jokaisella iteraatiolla otetaan kaksi pienintä solmua, yhdistetään ne uudeksi solmuksi, 
        joka saa painon, joka on näiden solmujen painojen summa. Uusi solmu lisätään takaisin prioriteettijonoon.
        */
        while (heap.size() > 1) {
            HuffmanSolmu vasen = heap.poll();
            HuffmanSolmu oikea = heap.poll();
            HuffmanSolmu uusi = new HuffmanSolmu(vasen, oikea);
            heap.add(uusi);
        }
        return heap.poll();
    }
    
    /*
    Käydään puu läpi rekursiivisesti ja luodaan binaarikoodit merkeille.
    Rekursiivisuus tarkoittaa, että funktio kutsuu itseään.
    Kun mennään vasemmalle, lisätään koodiin "0" ja oikealle mentäessä "1". 
    Kun saavutaan lehtisolmuun, tallennetaan merkki ja sen koodi map:iin. 
     */
    public void luoBinaarikoodit(HuffmanSolmu solmu, String koodi, Map<Character, String> koodit) {
        if (solmu.vasen == null && solmu.oikea == null) {
            koodit.put(solmu.merkki, koodi);
        } else {
            luoBinaarikoodit(solmu.vasen, koodi + "0", koodit);
            luoBinaarikoodit(solmu.oikea, koodi + "1", koodit);
        }
    }







    /*
    Seuraava osio on visualisointia varten. Ei ole tarpeellinen, 
    mutta auttoi hahmottamaan puun rakennetta ja koodien muodostumista.
    */

    //---------Visualisointia varten---------
    public void luoDotTiedosto(HuffmanSolmu juuri, String tiedostonNimi) throws IOException {
        
        if (juuri == null) return;

        StringBuilder dot = new StringBuilder();
        dot.append("digraph HuffmanPuu {\n");
        dot.append("node [shape=circle, fontname=\"Arial\"];\n");

        teeDotSolmut(juuri, dot);

        dot.append("}\n");
        Files.writeString(Paths.get(tiedostonNimi), dot.toString());
        System.out.println("Dot-tiedosto luotu: " + tiedostonNimi);
    }

    private void teeDotSolmut(HuffmanSolmu solmu, StringBuilder dot) {
        if (solmu == null) return;

        // Yksilöllinen tunniste jokaiselle oliolle
        int id = System.identityHashCode(solmu);

        if (solmu.vasen == null && solmu.oikea == null){ // Lehtisolmu
            String naytettava = (solmu.merkki == ' ') ? "Vali" :
                            (solmu.merkki == '\n') ? "\\\\n" : String.valueOf(solmu.merkki);
            dot.append(String.format("%d [shape=box, color=blue, style=filled, fillcolor=lightblue, label=\"%s\\n(%d)\"];\n", 
                id, naytettava, solmu.esiintyvyys));
        } else { // Sisäsolmu
            dot.append(String.format("%d [label=\"%d\"];\n", id, solmu.esiintyvyys));
        }

        if (solmu.vasen != null) {
            int vasenId = System.identityHashCode(solmu.vasen);
            dot.append(String.format("    %d -> %d [label=\"0\", color=red, fontcolor=red];\n", id, vasenId));
            teeDotSolmut(solmu.vasen, dot);
        }
        if (solmu.oikea != null) {
            int oikeaId = System.identityHashCode(solmu.oikea);
            dot.append(String.format("    %d -> %d [label=\"1\", color=green, fontcolor=green];\n", id, oikeaId));
            teeDotSolmut(solmu.oikea, dot);
        }
    }
    
    
}
