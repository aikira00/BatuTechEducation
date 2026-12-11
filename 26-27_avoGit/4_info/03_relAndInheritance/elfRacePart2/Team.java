package elfRacePart2;

public class Team {
    private String name;

    private static final int NUM_ELF =  4;

    //informazioni per gli elfi
    private Elf[] elves;
    private int countElf;
    // informazioni sui regali
    //nell'array ci sono regali pronti, regalo corrente e regali da fare... si potevano
    //usare più array e gestire spostamenti
    private Gift[] giftsToPrepare;
    private int countGiftToDo;
    private int countGiftDone;
    private int nextGiftToDo;
    //turno
    private int turns;

    public Team(String name, int numberOfGifts) {
        this.name = name;
        this.elves = new Elf[NUM_ELF];          // al massimo 4 elfi
        this.countElf = 0;
        if (numberOfGifts > 0) {
            this.giftsToPrepare = new Gift[numberOfGifts];
        } else {
            System.out.println(name + ": numero di regali non valido, ne aspetto 1");
            this.giftsToPrepare = new Gift[1];

        }

        this.nextGiftToDo = 0;
        this.turns = 0;
        this.countGiftDone = 0;
        this.countGiftToDo = 0;
    }

    public String getName() {
        return name;
    }

    public void addTeamMember(Elf e) {
        if (countElf == elves.length) {
            System.out.println(name + ": squadra piena, " + e.getName() + " resta fuori");
        } else {
            elves[countElf] = e;
            countElf++;
        }
    }

    public void receiveLetter(Letter l) {

        if (countGiftToDo < giftsToPrepare.length){
            Gift g = new Gift(countGiftToDo + 1, l);   // il contatore parte da 0, i regali da 1
        giftsToPrepare[countGiftToDo] = g;
        countGiftToDo++;
        }
        else{
            System.out.println(name + ": non aspetto altri regali, una letterina resta fuori");
        }
    }

    public void playTurn(){
        Gift curWorkingGift = null;

        if(!isFinished() && giftsToPrepare[nextGiftToDo] != null){
            //qui si potrebbe implementare una logica più efficiente
            //lavoro sul primo regalo che ha lo stato compatibile con elfo
            //metodo privato che cerca primo regalo con un certo stato
            curWorkingGift = giftsToPrepare[nextGiftToDo];
            System.out.println(name + ":");

            //continuo a lavorare su regalo corrente
            //alla fine il regalo potrebbe essere pronto oppure no
            for(int i = 0; i< countElf; i++){
                System.out.print("  ");
                elves[i].work(curWorkingGift);
            }

            //mando avanti contatori quando regalo completato
            if (curWorkingGift.getState().equals("pronto")){
                this.countGiftDone++;
                this.nextGiftToDo ++;
            }
            this.turns++; //nei turni dopo non gioca più e ricorda quando ha finito
        }
        //squadra finita: non gioca e non stampa niente


    }

    public int getTurns() {
        return this.turns;
    }

    public int getCountGiftDone(){
        return this.countGiftDone;
    }

    public boolean isFinished() {
        return countGiftDone == giftsToPrepare.length; // tutti quelli che doveva fare la squadra
    }

    // Babbo Natale ritira i regali: un array nuovo, solo quelli pronti
    public Gift[] deliver() {
        Gift[] sack = new Gift[this.countGiftDone];
        int n = 0;
        for (int i = 0; i < giftsToPrepare.length; i++) {
            if (giftsToPrepare[i] != null && giftsToPrepare[i].isReady()) {
                sack[n] = giftsToPrepare[i];
                n++;
            }
        }
        return sack;
    }

    @Override
    public String toString() {
        String s = name + " [";
        for (int i = 0; i < this.countElf; i++) {
            if (i > 0) {
                s = s + ", ";
            }
            s = s + elves[i]; //non è molto efficiente, bisognerebbe fare string builder
        }
        s = s + "]: " + countGiftDone + " regali pronti su " + this.countGiftToDo;
        if (isFinished()) {
            s = s + ", finito al turno " + turns;
        }
        return s;
    }
}
