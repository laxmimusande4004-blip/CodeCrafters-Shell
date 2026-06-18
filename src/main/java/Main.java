import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Main {

    static class Job {
        int jobId;
        Process process;
        String command;
        boolean done = false;

        Job(int jobId, Process process, String command) {
            this.jobId = jobId;
            this.process = process;
            this.command = command;
        }
    }

    private static final List<Job> jobs = new ArrayList<>();
    private static int nextJobId = 1;

    public static void main(String[] args) throws Exception {

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("$ ");
            System.out.flush();

            String input = reader.readLine();

            if (input == null) {
                break;
            }

            input = input.trim();

            if (input.isEmpty()) {
                continue;
            }

            if (input.equals("exit")) {
                break;
            }

           if (input.equals("jobs")) {
    printJobs();
    continue;
}

if (input.startsWith("type ")) {
    String cmd = input.substring(5).trim();

    if (cmd.equals("jobs")) {
        System.out.println("jobs is a shell builtin");
    } else {
        System.out.println(cmd + ": not found");
    }

    continue;
}
            boolean background = false;

            if (input.endsWith("&")) {
                background = true;
                input = input.substring(0, input.length() - 1).trim();
            }

            executeCommand(input, background);
        }
    }

    private static void executeCommand(String command,
                                       boolean background) throws IOException {

        List<String> parts = Arrays.asList(command.split("\\s+"));

        ProcessBuilder pb = new ProcessBuilder(parts);
        pb.redirectErrorStream(true);

       Process process = pb.start();

if (background) {
    forwardOutput(process);

    int jobId = nextJobId++;
    jobs.add(new Job(jobId, process, command));

    System.out.println("[" + jobId + "] " + process.pid());
} else {

    try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(process.getInputStream()))) {

        String line;
        while ((line = reader.readLine()) != null) {
            System.out.println(line);
        }
    }

    try {
        process.waitFor();
    } catch (InterruptedException ignored) {
    }
}
    }

    private static void forwardOutput(Process process) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                    System.out.flush();
                }

            } catch (IOException ignored) {
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private static void printJobs() {

        List<Job> jobsToRemove = new ArrayList<>();

        // Check all jobs for completion (non-blocking)
        for (Job job : jobs) {
    if (!job.done) {
        try {
            if (job.process.waitFor(0, TimeUnit.MILLISECONDS)) {
    job.done = true;
}
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
        // Find highest and second-highest job IDs
        int highest = -1;
        int secondHighest = -1;

        for (Job job : jobs) {
            if (job.jobId > highest) {
                secondHighest = highest;
                highest = job.jobId;
            } else if (job.jobId > secondHighest) {
                secondHighest = job.jobId;
            }
        }

        // Print jobs
        for (Job job : jobs) {

            char marker = ' ';

            if (job.jobId == highest) {
                marker = '+';
            } else if (job.jobId == secondHighest) {
                marker = '-';
            }

            String status = job.done ? "Done" : "Running";

            System.out.printf(
                    "[%d]%c  %-24s %s%n",
                    job.jobId,
                    marker,
                    status,
                    job.command
            );

            // Done jobs are displayed once, then removed
            if (job.done) {
                jobsToRemove.add(job);
            }
        }

        jobs.removeAll(jobsToRemove);
    }
}