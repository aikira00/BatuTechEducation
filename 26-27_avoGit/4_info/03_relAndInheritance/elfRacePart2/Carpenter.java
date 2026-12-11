package elfRacePart2;

public class Carpenter extends Elf {
    public Carpenter(String name) {
        super(name);
    }

    @Override
    public void work(Gift g) {
        String curGiftState = g.getState();
        if (curGiftState.equals("da costruire")) {
            boolean isDone = g.buildGift();
            if(isDone){
                System.out.println(getName() + " costruisce il regalo " + g.getNumber());
            }
            else{
                System.out.println(getName() + " ha provato a costruire il regalo " + g.getNumber()
                        + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
            }
        } else {
            System.out.println(getName() + ": non tocca a me");
        }
        System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
    }

    @Override
    public String toString() {
        return getName() + " (falegname)";
    }
}
