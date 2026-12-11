package elfRacePart2;

public class Handyman extends Elf {
    public Handyman(String name) {
        super(name);
    }

    @Override
    public void work(Gift g) {
        String curGiftState = g.getState();
        boolean isDone = false;
        if (curGiftState.equals("in attesa")) {
            isDone = g.readLetter();
        } else if (curGiftState.equals("da costruire")){
            isDone = g.buildGift();
        }
        else if (curGiftState.equals("da incartare")) {
            isDone = g.wrapGift();
        }
        System.out.println(getName() + " fa quello che serve: il regalo " + g.getNumber()
                + " ora è " + g.getState());
        System.out.println(getName() + " Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
    }

    @Override
    public String toString() {
        return getName() + " (tuttofare)";
    }
}
