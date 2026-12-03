public class Main {

    // Konfiguracioni parametri simulacije
    private static final String NAZIV_RAMPE = "Kragujevac";
    private static final int BROJ_STANICA = 3;
    private static final long SREDNJE_VREME_DOLASKA = 1000; // milisekunde

    private static final int[] PUTARINE = {100, 150, 200, 300};

    private static final long VREME_DO_PRVOG_ISPISA = 5000; // 5 sekundi
    private static final long VREME_DO_ZATVARANJA = 5000;   // dodatnih 5 sekundi

    public static void main(String[] args) {
        AktivnaNaplatnaRampa rampa = null;

        try {
            // Kreiranje cenovnika.
            Cenovnik cenovnik = new Cenovnik(PUTARINE);

            // Kreiranje uzorne naplatne stanice koja će se kopirati pri
            // stvaranju stanica naplatne rampe.
            NaplatnaStanica uzorak = new NaplatnaStanica();
            uzorak.postaviCenovnik(cenovnik);

            // Kreiranje naplatne rampe.
            rampa = new AktivnaNaplatnaRampa(
                NAZIV_RAMPE,
                BROJ_STANICA,
                SREDNJE_VREME_DOLASKA,
                uzorak
            );

            // Otvaranje rampe i pokretanje simulacije.
            rampa.otvori(cenovnik);
            System.out.println("Naplatna rampa je otvorena.");

            // Čekanje pre prvog ispisa.
            Thread.sleep(VREME_DO_PRVOG_ISPISA);

            System.out.println("\nStanje rampe nakon prvog perioda rada:");
            System.out.println(rampa);

            // Dodatni period rada rampe.
            Thread.sleep(VREME_DO_ZATVARANJA);

            // Zatvaranje rampe i završni ispis.
            rampa.zatvori();
            System.out.println("\nNaplatna rampa je zatvorena.");
            System.out.println("Konačno stanje rampe:");
            System.out.println(rampa);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Glavna nit je prekinuta: " + e.getMessage());

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Greška u radu programa: " + e.getMessage());

        } finally {
            // Uništavanje rampe se izvršava i u slučaju greške.
            if (rampa != null) {
                rampa.unisti();
                System.out.println("\nNaplatna rampa je uništena.");
            }
        }
    }
}
