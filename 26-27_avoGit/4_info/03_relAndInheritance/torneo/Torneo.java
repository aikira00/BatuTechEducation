package torneo;

// Compone le partite (le crea lui),
// si associa alle squadre (create fuori e iscritte)
public class Torneo {
    private static final int MAX_SQUADRE = 4;
    private static final int MAX_PARTITE = 16;
    private static final int PUNTI_VITTORIA = 3;

    private String nome;
    private String data;          // AAAA-MM-GG, non validata
    private String videogioco;
    private Squadra[] iscritte;
    private int numIscritte;
    private Partita[] partite;
    private int numPartite;

    public Torneo(String nome, String data, String videogioco) {
        if (nome.length() == 0) {
            System.out.println("Nome vuoto: metto \"Senza nome\"");
            this.nome = "Senza nome";
        } else {
            this.nome = nome;
        }
        this.data = data;
        this.videogioco = videogioco;
        this.iscritte = new Squadra[MAX_SQUADRE];
        this.numIscritte = 0;
        this.partite = new Partita[MAX_PARTITE];
        this.numPartite = 0;
    }

    public boolean nuovaPartita(Squadra a, Squadra b, int durata) {
        if (numPartite == partite.length) {
            System.out.println("Calendario pieno");
            return false;
        }
        partite[numPartite] = new Partita(numPartite + 1, durata, a, b);
        numPartite++;
        return true;
    }

    public boolean iscrivi(Squadra s) {
        if (numIscritte == iscritte.length) {
            System.out.println("Torneo al completo");
            return false;
        }
        iscritte[numIscritte] = s;
        numIscritte++;
        return true;
    }

    public void giocaPartita(int numero) {
        if (numero < 1 || numero > numPartite) {
            System.out.println("Partita inesistente");
        } else {
            Partita p = partite[numero - 1];      // la partita 1 sta nella cella 0
            Squadra vincitrice;
            if (Math.random() < 0.5) {
                vincitrice = p.getSquadraA();
            } else {
                vincitrice = p.getSquadraB();
            }
            vincitrice.aggiungiPunti(PUNTI_VITTORIA);
            System.out.println("Partita " + numero + ": vince " + vincitrice.getNome());
        }
    }

    // A parità di punteggio resta la prima trovata; senza squadre iscritte restituisce null
    public Squadra vincitore() {
        Squadra migliore = iscritte[0];
        for (int i = 1; i < numIscritte; i++) {
            if (iscritte[i].getPunteggio() > migliore.getPunteggio()) {
                migliore = iscritte[i];
            }
        }
        return migliore;
    }

    @Override
    public String toString() {
        return nome + " (" + data + ", " + videogioco + "): "
                + numIscritte + " squadre, " + numPartite + " partite in calendario";
    }
}
