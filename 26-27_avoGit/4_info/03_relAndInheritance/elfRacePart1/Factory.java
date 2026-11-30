package elfRacePart1;

public class Factory {
    private Team[] teams;
    private int countTeam;
    private int totalTurns;

    private static final int NUM_TEAM =  4;


    public Factory(int turns) {
        this.teams = new Team[NUM_TEAM];         // al massimo 4 squadre
        this.countTeam = 0;
        this.totalTurns = turns;
    }

    public void add(Team t) {
        if (this.countTeam == NUM_TEAM) {
            System.out.println("Fabbrica piena, squadra " + t.getName() + " resta fuori");
        } else {
            teams[this.countTeam] = t;
            this.countTeam++;
        }
    }

    public void race() {
        if (this.totalTurns <= 0) {
            System.out.println("Con " + this.totalTurns + " turni la gara non si fa");
        } else {
            System.out.println("Le squadre in gara:");
            for (int i = 0; i < this.countTeam; i++) {
                System.out.println(teams[i]);
            }
            for (int t = 1; t <= this.totalTurns; t++) {
                System.out.println("--- Turno " + t + " ---");
                for (int i = 0; i < this.countTeam; i++) {
                    this.teams[i].playTurn();
                }
            }
            System.out.println("--- Risultati ---");
            for (int i = 0; i < this.countTeam; i++) {
                System.out.println(this.teams[i]);
            }
        }
    }
    //non gestiamo squadre pari merito
    public Team getBestTeam() {
        Team best = null;
        for (int i = 0; i < this.countTeam; i++) {
            Team cur = this.teams[i];
            if (cur.isFinished()) {
                if (best == null
                        || cur.getCountGiftDone() >= best.getCountGiftDone() && cur.getTurns() < best.getTurns()) {
                    best = cur;
                }
            }
        }
        return best;
    }
}
