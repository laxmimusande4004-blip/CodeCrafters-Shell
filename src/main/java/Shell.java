import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {

    // Model class to track background jobs
    static class Job {
        int id;
        long pid;
        Process process;
        String command;
        String status; // "Running" or "Done"

        public Job(int id, Process process, String command) {
            this.id = id;
            this.process = process;
            this.pid = process.toHandle().pid();
            this.command = command;
            this.status = "Running";
        }
    }

    private static final List<Job> jobTable = new ArrayList<>();
    private static int nextJobId = 1;

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("$ ");
            String input = reader.readLine();
            if (input == null) break;
            input = input.trim();
            if (input.isEmpty()) continue;

            if (input.equals("jobs")) {
                handleJobsCommand();
            } else if (input.endsWith("&")) {
                String command = input.substring(0, input.length() - 1).trim();
                startBackgroundJob(command);
            } else {
                executeForegroundCommand(input);
            }
        }
    }

    private static void startBackgroundJob(String command) {
        try {
            // Note: Basic splitting. If commands have arguments with spaces, 
            // you might need a more sophisticated shell lexer/tokenizer.
            String[] args = command.split("\\s+");
            ProcessBuilder pb = new ProcessBuilder(args);
            Process process = pb.start();

            Job job = new Job(nextJobId, process, command);
            jobTable.add(job);

            System.out.printf("[%d] %d\n", job.id, job.pid);
            nextJobId++;
        } catch (Exception e) {
            System.err.println("Failed to start background job: " + e.getMessage());
        }
    }

    private static void handleJobsCommand() {
        // 1. Reap multiple jobs non-blockingly
        for (Job job : jobTable) {
            if (job.status.equals("Running") && !job.process.isAlive()) {
                job.status = "Done";
            }
        }

        // 2. Sort to safely calculate markers based on the current active list
        List<Job> sortedJobs = new ArrayList<>(jobTable);
        sortedJobs.sort(Comparator.comparingInt(j -> j.id));

        int highestId = -1;
        int secondHighestId = -1;

        if (!sortedJobs.isEmpty()) {
            highestId = sortedJobs.get(sortedJobs.size() - 1).id;
        }
        if (sortedJobs.size() > 1) {
            secondHighestId = sortedJobs.get(sortedJobs.size() - 2).id;
        }

        // 3. Print the jobs with dynamic indicators
        for (Job job : sortedJobs) {
            char marker = ' ';
            if (job.id == highestId) {
                marker = '+';
            } else if (job.id == secondHighestId) {
                marker = '-';
            }

            // Append the & back to the string to match standard 'jobs' specification output
            String displayCmd = job.command + " &";
            System.out.printf("[%d]%c  %-24s%s\n", job.id, marker, job.status, displayCmd);
        }

        // 4. Purge phase: Clear out completed tasks so they disappear on the next call
        jobTable.removeIf(job -> job.status.equals("Done"));
    }

    private static void executeForegroundCommand(String command) {
        try {
            String[] args = command.split("\\s+");
            Process process = new ProcessBuilder(args).inheritIO().start();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Command execution failed: " + e.getMessage());
        }
    }
}