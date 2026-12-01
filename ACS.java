
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.PriorityQueue;

public class ACS {

    private static final int AGING_CONSTANT = 4; // priority improves by 1 for every 4 time units waited in tier 2

    private ArrayList<Process> processList;
    private Integer quantumTime;
    private Integer contextSwitchingTime;

    public ACS(ArrayList<Process> processList, int quantumTime, int contextSwitchingTime) {
        this.processList = processList;
        this.quantumTime = quantumTime;
        this.contextSwitchingTime = contextSwitchingTime;
    }

    void sortProcessesByArrivalTime() {
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));
    }

    public void run() {
        System.out.println("Running Adaptive Container Scheduler (ACS)...");

        sortProcessesByArrivalTime();

        Deque<Process> tier1 = new ArrayDeque<>();
        ArrayList<Process> processById = new ArrayList<>(Collections.nCopies(processList.size() + 1, null));
        ArrayList<Integer> tier2EntryTime = new ArrayList<>(Collections.nCopies(processList.size() + 1, 0)); // when each process entered tier 2 (for aging)
        PriorityQueue<Process> tier2 = new PriorityQueue<>(
                Comparator.comparingInt(Process::getCurrentPriority)
                        .thenComparingInt(Process::getArrivalTime)
                        .thenComparingInt(Process::getId));

        for (Process p : processList) {
            processById.set(p.getId(), p);
        }

        Integer currentTime = 0, curProcessIdx = 0, currentRunningProcessId = -1, runningTime = 0;
        int runningTier = 0, lastRunProcessId = -1, switchTimeLeft = 0, finishedCount = 0;

        while (finishedCount < processList.size()) {

            // Step 1 : Add newly arrived processes to the ready queue
            while (curProcessIdx < processList.size() && processList.get(curProcessIdx).getArrivalTime() <= currentTime) {
                tier1.addLast(processList.get(curProcessIdx));
                curProcessIdx++;
            }

            // Aging tier2 every second because why not :)
            ageTier2(tier2, tier2EntryTime, currentTime);

            // Step 2 : If no process is running, select the next process to run
            if (currentRunningProcessId == -1) {
                Process next = null;

                if (!tier1.isEmpty()) {
                    next = tier1.pollFirst();
                    runningTier = 1;
                } else if (!tier2.isEmpty()) {
                    next = tier2.poll();
                    runningTier = 2;
                }

                if (next != null) {
                    currentRunningProcessId = next.getId();
                    runningTime = 0;

                    if (lastRunProcessId != -1 && lastRunProcessId != next.getId()) {
                        switchTimeLeft = contextSwitchingTime;
                    }

                    lastRunProcessId = next.getId();
                }
            }

            /*

            1. if a process is running in tier 1, it will continue to run until its quantum time expires or it finishes execution.
            2. if a process is running in tier 2, it will continue to run until it finishes execution.

             */
            if (currentRunningProcessId != -1) {
                Process running = processById.get(currentRunningProcessId);

                if (switchTimeLeft > 0) {
                    System.out.println();
                    printTimeStep(currentTime, "Context switch loads P" + running.getId(), running, runningTier, tier1, tier2);

                    switchTimeLeft--;
                    currentTime++;

                } else {
                    System.out.println();
                    printTimeStep(currentTime, "Running P" + running.getId(), running, runningTier, tier1, tier2);

                    running.decrementRemainingTime();
                    runningTime++;
                    currentTime++;

                    if (running.getRemainingTime() == 0) {
                        // process finished
                        finishedCount++;
                        running.setFinishTime(currentTime);
                        currentRunningProcessId = -1;
                        runningTime = 0;
                        runningTier = 0;
                    } else if (runningTier == 1 && runningTime >= quantumTime) {
                        // move to tier 2 if it has not finished execution and its quantum time has expired
                        tier2.add(running);
                        tier2EntryTime.set(running.getId(), currentTime);
                        currentRunningProcessId = -1;
                        runningTime = 0;
                        runningTier = 0;
                    }
                }
            } else {
                System.out.println();
                printTimeStep(currentTime, "No processes are running", null, 0, tier1, tier2);
                currentTime++;
            }
        }

        System.out.println();
        printTimeStep(currentTime, "All processes finished", null, 0, tier1, tier2);
        printResults();
    }

    private void ageTier2(PriorityQueue<Process> tier2, ArrayList<Integer> tier2EntryTime, int currentTime) {
        ArrayList<Process> waitingProcesses = new ArrayList<>(tier2);
        tier2.clear();

        for (Process p : waitingProcesses) {
            int waitedTime = currentTime - tier2EntryTime.get(p.getId());
            p.setCurrentPriority(Math.max(0, p.getInitialPriority() - waitedTime / AGING_CONSTANT));
            tier2.add(p);
        }
    }

    private void printTimeStep(int currentTime, String status, Process running, int runningTier,
            Deque<Process> tier1, PriorityQueue<Process> tier2) {
        ArrayList<Process> tier1List = new ArrayList<>(tier1);
        ArrayList<Process> tier2List = new ArrayList<>(tier2);
        tier2List.sort(tier2.comparator());

        if (running != null) {
            if (runningTier == 1) {
                tier1List.add(0, running);
            } else {
                tier2List.add(0, running);
            }
        }

        System.out.println("Time " + currentTime + " | " + status);
        System.out.println("    Tier 1: " + tierToString(tier1List));
        System.out.println("    Tier 2: " + tierToString(tier2List));
    }

    private String tierToString(ArrayList<Process> tier) {
        if (tier.isEmpty()) {
            return "[Empty]";
        }

        StringBuilder ret = new StringBuilder("[");

        for (int i = 0; i < tier.size(); i++) {
            Process p = tier.get(i);

            if (i > 0) {
                ret.append(", ");
            }

            ret.append("P");
            ret.append(p.getId());
            ret.append(" (remaining: ");
            ret.append(p.getRemainingTime());
            ret.append(", Priority: ");
            ret.append(p.getCurrentPriority());
            ret.append(")");
        }

        return ret.append("]").toString();
    }

    private void printResults() {
        ArrayList<Process> results = new ArrayList<>(processList);
        results.sort(Comparator.comparingInt(Process::getId));

        System.out.println();
        System.out.println("Process | Arrival | Finish | Turnaround | Waiting");
        double totalTurnaround = 0, totalWaiting = 0;

        for (Process p : results) {
            System.out.printf("P%-6d | %-7d | %-6d | %-10d | %-7d\n",
                    p.getId(), p.getArrivalTime(), p.getFinishTime(),
                    p.getTurnaroundTime(), p.getWaitingTime());

            totalTurnaround += p.getTurnaroundTime();
            totalWaiting += p.getWaitingTime();
        }

        int n = results.size();
        System.out.printf("%nAverage Turnaround Time: %.3f\n", totalTurnaround / n);
        System.out.printf("Average Waiting Time: %.3f\n", totalWaiting / n);
    }
}
