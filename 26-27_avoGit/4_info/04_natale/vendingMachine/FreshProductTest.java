package vendingMachine;

// passo 5 (bonus)
public class FreshProductTest {
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine();
        FreshProduct yogurt = new FreshProduct("Yogurt", 130, 3, 2);
        vm.load(yogurt);
        vm.load(new Product("Acqua", 100, 5));
        System.out.println(vm);
        vm.sell("Yogurt", 200);
        yogurt.nextDay();
        yogurt.nextDay();
        vm.sell("Yogurt", 200);
        vm.sell("Acqua", 100);
        System.out.println(vm);
    }
}
