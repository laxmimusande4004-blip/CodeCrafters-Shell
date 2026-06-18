import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Shell {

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

    // Central job table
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
                // Handle launching a background job
                String command = input.substring(0, input.length() - 1).trim();
                startBackgroundJob(command);
            } else {
                // Execute normal foreground command (simplified)
                executeForegroundCommand(input);
            }
        }
    }

    private static void startBackgroundJob(String command) {
        try {
            // Split command by whitespace (naive implementation)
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
        // 1. Reaping Phase: Check all jobs to see if they've transitioned to 'Done'
        for (Job job : jobTable) {
            // Using non-blocking check: !process.isAlive() means it has terminated
            if (job.status.equals("Running") && !job.process.isAlive()) {
                job.status = "Done";
            }
        }

        // 2. Marker Calculation Phase: Assign markers based on CURRENTly listed jobs
        // Sort active jobs by job ID to find the highest and second highest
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

        // 3. Output Phase: Print the jobs with correct alignment and markers
        for (Job job : sortedJobs) {
            char marker = ' ';
            if (job.id == highestId) {
                marker = '+';
            } else if (job.id == secondHighestId) {
                marker = '-';
            }

            // Append & back to background commands in output to match tester format if required
            String displayCmd = job.command + " &";
            
            // Format example: [1]+  Running                 sleep 100 &
            System.out.printf("[%d]%c  %-24s%s\n", job.id, marker, job.status, displayCmd);
        }

        // 4. Purge Phase: Remove jobs that were reported as 'Done' so they don't show up next time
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