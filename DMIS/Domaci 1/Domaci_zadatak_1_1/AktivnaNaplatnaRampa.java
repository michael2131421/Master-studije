import java.util.Random;

/**
 * Aktivna naplatna rampa koja u pozadinskoj niti simulira dolaske vozila.
 */
public class AktivnaNaplatnaRampa {

    private final String naziv;
    private final NaplatnaStanica[] stanice;
    private final long srednjeVreme;
    private final Random slucajniGenerator = new Random();

    private volatile boolean otvorena;
    private volatile boolean unistena;
    private Thread nitDolazaka;

    /**
     * @param naziv naziv rampe
     * @param brojStanica broj naplatnih stanica na rampi
     * @param tsr srednje vreme između dolazaka vozila, u milisekundama
     * @param uzorak stanica koja se kopira pri stvaranju svake stanice rampe
     */
    public AktivnaNaplatnaRampa(
            String naziv,
            int brojStanica,
            long tsr,
            NaplatnaStanica uzorak) {

        if (naziv == null || naziv.trim().isEmpty()) {
            throw new IllegalArgumentException("Naziv rampe ne sme biti prazan.");
        }
        if (brojStanica <= 0) {
            throw new IllegalArgumentException("Broj stanica mora biti pozitivan.");
        }
        if (tsr <= 0) {
            throw new IllegalArgumentException("Srednje vreme dolazaka mora biti pozitivno.");
        }
        if (uzorak == null) {
            throw new IllegalArgumentException("Uzorak naplatne stanice ne sme biti null.");
        }

        this.naziv = naziv;
        this.srednjeVreme = tsr;
        this.stanice = new NaplatnaStanica[brojStanica];

        for (int i = 0; i < brojStanica; i++) {
            this.stanice[i] = new NaplatnaStanica(uzorak);
        }

        this.otvorena = false;
        this.unistena = false;
    }

    /**
     * Otvara rampu, postavlja novi cenovnik na sve stanice i pokreće simulaciju.
     */
    public synchronized void otvori(Cenovnik noviCenovnik) {
        if (unistena) {
            throw new IllegalStateException("Rampa je uništena i ne može se otvoriti.");
        }
        if (otvorena) {
            throw new IllegalStateException("Rampa je već otvorena.");
        }
        if (noviCenovnik == null) {
            throw new IllegalArgumentException("Cenovnik ne sme biti null.");
        }

        for (NaplatnaStanica stanica : stanice) {
            stanica.postaviCenovnik(noviCenovnik);
        }

        otvorena = true;
        nitDolazaka = new Thread(this::simulirajDolazakVozila,
                                 "DolazakVozila-" + naziv);
        nitDolazaka.setDaemon(true);
        nitDolazaka.start();
    }

    /**
     * Zatvara rampu i zaustavlja simulaciju dolazaka.
     */
    public synchronized void zatvori() {
        if (unistena) {
            throw new IllegalStateException("Rampa je već uništena.");
        }
        if (!otvorena) {
            throw new IllegalStateException("Rampa nije otvorena.");
        }

        otvorena = false;

        if (nitDolazaka != null) {
            nitDolazaka.interrupt();
            try {
                nitDolazaka.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            nitDolazaka = null;
        }
    }

    /**
     * Zaustavlja rampu i oslobađa njene resurse.
     */
    public synchronized void unisti() {
        if (unistena) {
            return;
        }

        if (otvorena) {
            zatvori();
        }

        unistena = true;
    }

    /**
     * Vraća ukupan iznos naplaćen od poslednjeg otvaranja rampe.
     */
    public synchronized int dohvatiNaplaceno() {
        int ukupno = 0;

        for (NaplatnaStanica stanica : stanice) {
            ukupno += stanica.dohvatiNaplaceniIznos();
        }

        return ukupno;
    }

    private void simulirajDolazakVozila() {
        while (otvorena && !Thread.currentThread().isInterrupted()) {
            try {
                double faktor = 0.7 + slucajniGenerator.nextDouble() * 0.6;
                long cekanje = Math.max(1L, (long) (srednjeVreme * faktor));
                Thread.sleep(cekanje);

                if (!otvorena || Thread.currentThread().isInterrupted()) {
                    break;
                }

                int brojStanice = slucajniGenerator.nextInt(stanice.length);
                NaplatnaStanica stanica = stanice[brojStanice];

                // Broj kategorija određuje dozvoljeni interval [0, brojKategorija-1].
                // Cenovnik je postavljen na svim stanicama prilikom otvaranja.
                int brojKategorija = dohvatiBrojKategorija(stanica);
                int kategorija = slucajniGenerator.nextInt(brojKategorija);

                stanica.naplati(new KategorizovanoVozilo(kategorija));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (IllegalStateException | IllegalArgumentException e) {
                // Ako se pojavi greška u toku simulacije, prekidamo dolaske.
                break;
            }
        }
    }

    private int dohvatiBrojKategorija(NaplatnaStanica stanica) {
        // Broj kategorija se određuje preko trenutno postavljenog cenovnika.
        // Pomoćna metoda je implementirana preko broja kategorija dostupnog iz cenovnika.
        return stanica.dohvatiBrojKategorija();
    }

    @Override
    public synchronized String toString() {
        StringBuilder opis = new StringBuilder();
        opis.append(naziv)
            .append("(")
            .append(dohvatiNaplaceno())
            .append("):");

        for (int i = 0; i < stanice.length; i++) {
            if (i > 0) {
                opis.append(",");
            }
            opis.append(stanice[i]);
        }

        return opis.toString();
    }
}
