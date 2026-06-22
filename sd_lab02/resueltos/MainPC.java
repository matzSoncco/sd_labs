public class MainPC {
    public static void main(String[] args) {
        CubbyHole c = new CubbyHole();

        Productor p1 = new Productor(c, 1);
        Consumidor c1 = new Consumidor(c, 1);

        System.out.println("Iniciando simulación Productor-Consumidor...");
        p1.start();
        c1.start();
    }
}
