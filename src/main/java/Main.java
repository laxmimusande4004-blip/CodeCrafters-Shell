import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            // Print prompt
            System.out.print("$ ");

            // Read input
            String input = scanner.nextLine();

            // Exit builtin
            if (input.equals("exit")) {
                break;
            }

            // Echo builtin
            else if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
            }

            // Type builtin
            else if (input.startsWith("type ")) {

                String command = input.substring(5);

                // Check builtins
                if (command.equals("echo") ||
                    command.equals("exit") ||
                    command.equals("type")) {

                    System.out.println(command + " is a shell builtin");
                } else {

                    String pathEnv = System.getenv("PATH");
                    String[] directories = pathEnv.split(File.pathSeparator);

                    boolean found = false;

                    for (String dir : directories) {

                        Path filePath = Path.of(dir, command);

                        if (Files.exists(filePath) && Files.isExecutable(filePath)) {
                            System.out.println(command + " is " + filePath.toString());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(command + ": not found");
                    }
                }
            }

            // Invalid command
            else {
                System.out.println(input + ": command not found");
            }
        }

        scanner.close();
    }
}