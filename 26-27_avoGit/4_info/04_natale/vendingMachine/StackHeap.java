package vendingMachine;

// passo 1: prevedete l'output e disegnate stack e heap ai tre PUNTI
public class StackHeap {
    public static void main(String[] args) {
        Bottle a = new Bottle(500);
        Bottle b = new Bottle(300);
        Bottle c = a;
        c.drink(100);
        // PUNTO 1
        System.out.println("a: " + a.getMl() + ", b: " + b.getMl() + ", c: " + c.getMl());
        System.out.println(a == c);
        System.out.println(a == b);

        a.pourInto(b, 150);
        System.out.println("a: " + a.getMl() + ", b: " + b.getMl() + ", c: " + c.getMl());

        c = b;
        a = null;
        // PUNTO 3
        System.out.println("b: " + b.getMl() + ", c: " + c.getMl());

        Bottle d = new Bottle(450);
        System.out.println(b == d);
        System.out.println(b.equals(d));
    }
}
