package torneo;

// Aggrega i giocatori, che nascono fuori e le vengono passati
public class Squadra {
    private static final int MAX_GIOCATORI = 5;

    private String nome;
    private int punteggio;
    private Giocatore[] giocatori;
    private int numGiocatori;

    public Squadra(String nome) {
        this.nome = nome;
        this.punteggio = 0;
        this.giocatori = new Giocatore[MAX_GIOCATORI];
        this.numGiocatori = 0;
    }

    public boolean aggiungi(Giocatore g) {
        if (numGiocatori == giocatori.length) {
            System.out.println("Squadra al completo");
            return false;
        }
        giocatori[numGiocatori] = g;
        numGiocatori++;
        return true;
    }

    public void aggiungiPunti(int punti) {
        punteggio = punteggio + punti;
    }

    public String getNome() {
        return nome;
    }

    public int getPunteggio() {
        return punteggio;
    }
}
