import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;






// HuffmanApp pääohjelma. Sisältää metodit tekstin pakkaamiseen Huffman-koodauksella ja 
// purkamiseen takaisin alkuperäiseksi tekstiksi.


public class HuffmanApp {
    private HuffmanSolmu juuri;                                                         // yksityinen juuri-muuttuja
    private final Map<Character, String> huffmanKoodit = new HashMap<>();               // Map, joka tallentaa merkit ja niiden vastaavat Huffman-koodit

    public Map<Character,Integer> laskeMerkit(String teksti) {                          // Julkinen Map-metodi, joka laskee merkkien esiintymismäärät tekstissä
        Map<Character, Integer> esiintyvyys = new HashMap<>();                          // Käydään teksti läpi merkki kerrallaan ja lasketaan esiintymismäärät
        for (char c : teksti.toCharArray()) {
            esiintyvyys.put(c, esiintyvyys.getOrDefault(c, 0) + 1);       // getOrDefault-metodi hakee merkin nykyisen esiintymismäärän tai palauttaa 0, jos merkkiä ei vielä ole Mapissä, ja lisää siihen 1
        }
        return esiintyvyys;
    }





    

    public String pakkaaTeksti(String teksti) {
        if (teksti == null || teksti.isEmpty()) {
            return "";                                                      // Palauta tyhjä merkkijono, jos syöte on tyhjä
        }
        Map<Character, Integer> counts = laskeMerkit(teksti);               // annetaan laskeMerkit-metodille teksti, joka palauttaa merkkien kpl-määrät
        HuffmanPuu puu = new HuffmanPuu();                                  // luodaa HuffmanPuu- olio, joka rakentaa Huffman-puun
        juuri = puu.rakennaPuu(counts);                                     // juuri-muuttujaan tallennetaan puun tavujen määrä rakennaPuu- metodin avulla

        huffmanKoodit.clear();                                              // Tyhjennetään vanhat koodit ennen uusien luomista
        puu.luoBinaarikoodit(juuri, "", huffmanKoodit);               // luodaan binaarikoodit puun juuresta alkaen
        StringBuilder pakattuTeksti = new StringBuilder();                  // luodaam StringBuilder-olio, johon tallennetaan pakattu teksti
        for (char c : teksti.toCharArray()) {                               // merkki kerrallaan teksti läpi
            pakattuTeksti.append(huffmanKoodit.get(c));                     // haetaan merkille vastaava Huffman-koodi ja lisätään se pakattuun tekstiin
        }
        return pakattuTeksti.toString();                                    // palautetaan pakattu teksti merkkijonona
    }







    public String puraTeksti(String bittijono) {                        // Tämä metodi purkaa binäärikoodatun tekstin takaisin alkuperäiseksi tekstiksi.
        StringBuilder tulos = new StringBuilder();                      // Rakennetaan merkkijono puretusta tekstistä
        HuffmanSolmu nykyinen = juuri;                                  // Aloitetaan juuresta

        for (int i = 0; i < bittijono.length(); i++) {                  // Käydään läpi bittijonon bitit yksi kerrallaan
            char bitti = bittijono.charAt(i);                           // Siirrytään vasemmalle tai oikealle puussa bitin mukaan
            if (bitti == '0') {                                         // Vasen haara
                nykyinen = nykyinen.vasen;                              // Oikea haara
            } else {
                nykyinen = nykyinen.oikea;                              // Jos saavutaan lehtisolmuun, lisätään merkki purettuun tekstiin
            }

            // Lehtisolmu tunnistetaan siitä ettei sillä ole lapsia.
            if (nykyinen.vasen == null && nykyinen.oikea == null) {
                tulos.append(nykyinen.merkki);
                nykyinen = juuri;                                       // Palataan juurelle seuraavaa merkkiä varten
            }
        }
        return tulos.toString();
    }



    /*ASCII-binäärikoodin esitysmetodi. Ei ole tarpeellinen, mutta auttoi 
    hahmottamaan alkuperäisen tekstin ja binäärikoodin välistä eroa. */
    public String naytaAlkuperainenBinaarina(String teksti) {                       // Apu-metodi, joka näyttää alkuperäisen tekstin ASCII-binaarikoodattuna. 
        StringBuilder tulos = new StringBuilder();                                  // Käydään teksti läpi merkki kerrallaan, muunnetaan jokainen merkki 8-bittiseksi binäärilukuksi ja lisätään se tulos-StringBuilderiin
        for (char c : teksti.toCharArray()) {
            String binaari = String.format("%8s",
            Integer.toBinaryString(c)).replace(' ', '0');          // Muunnetaan merkki binäärilukuksi, joka on 8 bittiä pitkä, ja täytetään tarvittaessa nollilla vasemmalle
            tulos.append(binaari);
        }
        return tulos.toString();
    }
    


    // Tämä on Main-metodi. Ohjelman käynnistyspiste.
    public static void main(String[] args) {
        HuffmanApp huffman = new HuffmanApp();

        Path polku = Paths.get("Tekstiviesti.txt");             // Avataan tekstitiedosto
        try {

            
            // 1. Luetaan teksti tiedostosta
            String sisalto = Files.readString(polku);
            System.out.println("\n".repeat (3));
            
            System.out.println("\nAlkuperäinen teksti ASCII binäärikoodattuna: ");
            System.out.println(huffman.naytaAlkuperainenBinaarina(sisalto));
            System.out.println(("\n"));
            System.out.println("Tekstiviestin sisältö:\n" + sisalto);
            
            // 2. Pakataan teksti
            Map<Character, Integer> esiintyvyydet = huffman.laskeMerkit(sisalto);       // Lasketaan merkkien kappalemäärät tekstissä
            String pakattu = huffman.pakkaaTeksti(sisalto);                             // Pakataan teksti Huffman-koodauksella

            // 3. Tulostetaan jokaisen merkin tiedot, merkki, esiintyvyys ja ASCII binäärikoodi.
            int alkuperainenTavut = sisalto.length();
            int alkuperainenBitit = alkuperainenTavut * 8; // oletus: 8 bittiä per merkki (ASCII)
            int pakattuBitit = pakattu.length();
            int pakattuTavut = (pakattuBitit + 7) / 8; // pyöristetään tavuihin ylöspäin

            System.out.println("\n--- Merkkikohtaiset eiintyvyydet ---");
            System.out.printf("%-5s | %-5s | %-10s%n", "Merkki", "kpl", "ASCII-bin");
            System.out.println("-------------------------------------");
            for (Map.Entry<Character, Integer> entry : esiintyvyydet.entrySet()) {
                char merkki = entry.getKey();
                int kpl = entry.getValue();
                // Korvataan erikoismerkit luettaviksi (esim. välilyönti)
                String naytettavaMerkki = (merkki =='\n') ? "\\n" : (merkki == ' ' ? "Väli" : String.valueOf(merkki));
                String asciiBinaari = String.format("%8s", Integer.toBinaryString(merkki)).replace(' ', '0');
                System.out.printf("%-5s | %-5d | %-10s%n", naytettavaMerkki, kpl, asciiBinaari);
            }


            // Tulostetaan Huffman-koodit merkeille
            System.out.println("\n--- Huffman-Binääri---");
            System.out.printf("%-5s | %-10s%n", "Merkki", "H-bin");
            System.out.println("--------------------------------");
            for (Map.Entry<Character, String> entry : huffman.huffmanKoodit.entrySet()) {
                char merkki = entry.getKey();
                String koodi = entry.getValue();
                String naytettavaMerkki = (merkki =='\n') ? "\\n" : (merkki == ' ' ? "Väli" : String.valueOf(merkki));
                System.out.printf("%-7s| %-10s%n", naytettavaMerkki, koodi);
            }

            
            double pakkaussuhde = (double)pakattuTavut / alkuperainenTavut * 100; // Lasketaan pakkaussuhde prosentteina

            // 4. Tulostetaan tilastot ja pakattu bittijono
            System.out.println("\nTilastot:");
            System.out.println("Alkuperäinen: " + alkuperainenBitit + " bittiä (" + alkuperainenTavut + " tavua)");
            System.out.println("Bittijonon pituus pakattuna: ");
            System.out.println("Pakattu: " + pakattuBitit + " bittiä (" + pakattuTavut + " tavua)");
            System.out.printf("Pakkaussuhde: %.2f%%%n", pakkaussuhde);


            // 5. Puretaan teksti ja tulostetaan purettu teksti, jotta voidaan varmistaa että pakkaus ja purku toimivat oikein.
            String purettu = huffman.puraTeksti(pakattu);
            System.out.println("\nPakattu bittijono: " + pakattu);
            
            System.out.println("\nPurettu teksti: " + purettu);
            System.out.println();
            
            


            /* Luodaan HuffmanPuu-olio, jotta voidaan
            tehdä dot-tiedosto puukaaviota varten */

            /* <- poista jos haluat luoda dot-tiedoston ja PDF. Vaatii Graphviz asennuksen.
            HuffmanPuu puu = new HuffmanPuu();
            // Visualisointi dot-tiedostona
            puu.luoDotTiedosto(huffman.juuri, "huffman_puu.dot");
            ProcessBuilder pb = new ProcessBuilder("dot", "-Tpdf", "huffman_puu.dot", "-o", "huffman_puu.pdf");
            pb.start();
                           ->  */ 

                


        } catch (IOException e) {
            System.out.println("Virhe");
        }

    }


}

// .dot tiedoston muuntaminen PDF:ksi Graphvizilla komentoriviltä:
// Graphviz pitää asentaa ensin tietokoneelle ja asentamisessa pitää valita "Add Graphviz to the system PATH" 
// asennusosoite on yleensä C:\Program Files (x86)\Graphviz\bin\
// dot -Tpdf huffman_puu.dot -o huffman_puu.pdf