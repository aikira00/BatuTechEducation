package elfRacePart2;

public class Elf {
    private String name;

    public Elf(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void work(Gift g) {
        String curGiftState = g.getState();
        System.out.println(name + ": non so fare niente");
        System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
    }

    @Override
    public String toString() {
        return name;
    }
}
