package torneo;

// Esempio d'uso
public class TorneoTestDrive {
    public static void main(String[] args) {
        Torneo t = new Torneo("Game Over", "2026-12-12", "Rocket League");

        Squadra rossi = new Squadra("Rossi");
        rossi.aggiungi(new Giocatore("Zed", 16, 7));
        rossi.aggiungi(new Giocatore("Lia", 17, 5));

        Squadra blu = new Squadra("Blu");
        blu.aggiungi(new Giocatore("Max", 16, 8));
        blu.aggiungi(new Giocatore("Ivo", 15, 3));

        t.iscrivi(rossi);
        t.iscrivi(blu);

        t.nuovaPartita(rossi, blu, 30); // partita 1
        t.nuovaPartita(blu, rossi, 30); // partita 2

        t.giocaPartita(1); // stampa, per esempio: Partita 1: vince Rossi
        t.giocaPartita(2); // stampa, per esempio: Partita 2: vince Blu
        t.giocaPartita(3); // stampa: Partita inesistente

        System.out.println(rossi.getPunteggio());
        System.out.println(t);
        System.out.println("Vince: " + t.vincitore().getNome()); // per esempio: Vince: Rossi
    }
}
