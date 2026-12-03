public class NaplatnaStanica {

    private static int sledeciId = 1;

    private final int id;
    private Cenovnik cenovnik;
    private int naplaceniIznos;

    public NaplatnaStanica() {
        this.id = sledeciId++;
        this.cenovnik = null;
        this.naplaceniIznos = 0;
    }

    public NaplatnaStanica(NaplatnaStanica stanica) {
        if (stanica == null) {
            throw new IllegalArgumentException(
                "Naplatna stanica za kopiranje ne sme biti null."
            );
        }

        this.id = sledeciId++;
        this.cenovnik = stanica.cenovnik;
        this.naplaceniIznos = 0;
    }

    public int dohvatiId() {
        return id;
    }

    public synchronized void postaviCenovnik(Cenovnik cenovnik) {
        if (cenovnik == null) {
            throw new IllegalArgumentException(
                "Cenovnik ne sme biti null."
            );
        }

        this.cenovnik = cenovnik;
        this.naplaceniIznos = 0;
    }

    public synchronized int naplati(Kategorizovano vozilo) {
        if (cenovnik == null) {
            throw new IllegalStateException(
                "Nije postavljen cenovnik."
            );
        }

        if (vozilo == null) {
            throw new IllegalArgumentException(
                "Vozilo ne sme biti null."
            );
        }

        int kategorija = vozilo.dohvatiKategoriju();
        int iznos = cenovnik.dohvatiPutarinu(kategorija);

        naplaceniIznos += iznos;
        return iznos;
    }

    public int dohvatiBrojKategorija() {
        if (cenovnik == null) {
            throw new IllegalStateException("Nije postavljen cenovnik.");
        }
        return cenovnik.dohvatiBrojKategorija();
    }

    public synchronized int dohvatiNaplaceniIznos() {
        return naplaceniIznos;
    }

    @Override
    public String toString() {
        return id + "(" + naplaceniIznos + ")";
    }
}
