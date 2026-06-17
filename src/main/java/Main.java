import java.util.Scanner;
public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            String input = scanner.nextLine();

            // Exit command
            if (input.equals("exit")) {
                break;
            }

            // Echo command
            else if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
            }

            // Invalid command
            else {
                System.out.println(input + ": command not found");
            }
        }

        scanner.close();
    }
}