import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            // Print prompt
            System.out.print("$ ");

            // Read input
            String input = scanner.nextLine();

            // Exit the shell
            if (input.equals("exit")) {
                break;
            }

            // Invalid command
            System.out.println(input + ": command not found");
        }

        scanner.close();
    }
}