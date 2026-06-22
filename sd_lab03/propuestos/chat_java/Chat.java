public class Chat {
    public static void main(String args[]) {
        if (args.length == 0) {
            System.out.println("Utilizacion: java Chat numero_puerto");
            System.exit(0);
        }
        try {
            int puerto = Integer.parseInt(args[0]);
            new VentanaChat(puerto);
        } catch (NumberFormatException e) {
            System.out.println("Puerto invalido: " + e);
        }
    }
}