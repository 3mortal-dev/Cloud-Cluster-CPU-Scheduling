
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.PriorityQueue;

public class SJF {

    private ArrayList<Process> processList;
    private Integer contextSwitchingTime;

    SJF(ArrayList<Process> processList, int contextSwitchingTime) {
        this.processList = processList;
        this.contextSwitchingTime = contextSwitchingTime;
    }

    void sortProcessesByArrivalTime() {
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));
    }

    void run() {
        System.out.println();
        System.out.println("Running Shortest Job First (SJF) Scheduling...");

        sortProcessesByArrivalTime();

        ArrayList<Process> processById = new ArrayList<>(Collections.nCopies(processList.size() + 1, null));
        PriorityQueue<Process> readyQueue = new PriorityQueue<>(
                Comparator.comparingInt(Process::getRemainingTime)
                        .thenComparingInt(Process::getArrivalTime)
                        .thenComparingInt(Process::getId));

        for (Process p : processList) {
            processById.set(p.getId(), p);
        }

        Integer currentTime = 0, curProcessIdx = 0, currentRunningProcessId = -1;
        int lastRunProcessId = -1, switchTimeLeft = 0, finishedCount = 0;

        while (finishedCount < processList.size()) {

            // Step 1 : Add newly arrived processes to the ready queue
            while (curProcessIdx < processList.size() && processList.get(curProcessIdx).getArrivalTime() <= currentTime) {
                readyQueue.add(processList.get(curProcessIdx));
                curProcessIdx++;
            }

            // Step 2 : If no process is running, select the next process to run
            if (currentRunningProcessId == -1) {
                if (!readyQueue.isEmpty()) {
                    currentRunningProcessId = readyQueue.peek().getId();

                    if (lastRunProcessId != -1 && lastRunProcessId != currentRunningProcessId) {
                        switchTimeLeft = contextSwitchingTime;
                    }

                    lastRunProcessId = currentRunningProcessId;
                }
            }

            if (currentRunningProcessId != -1) {
                if (switchTimeLeft > 0) {
                    System.out.println();
                    System.out.println("Time " + currentTime + " | Context switch loads P" + currentRunningProcessId);
                    System.out.println("    Queue : " + queueToString(readyQueue));

                    switchTimeLeft--;
                    currentTime++;

                } else {
                    Integer top = readyQueue.peek().getId();

                    if (!currentRunningProcessId.equals(top)) { // Preempt the current process if a new process with a shorter remaining time arrives
                        currentRunningProcessId = top;
                        switchTimeLeft = contextSwitchingTime;
                        lastRunProcessId = currentRunningProcessId;

                    } else {
                        System.out.println();
                        System.out.println("Time " + currentTime + " | Running P" + currentRunningProcessId);
                        System.out.println("    Queue : " + queueToString(readyQueue));

                        Process runningProcess = processById.get(currentRunningProcessId);
                        runningProcess.decrementRemainingTime();
                        currentTime++;

                        if (runningProcess.getRemainingTime() == 0) {
                            readyQueue.poll();
                            runningProcess.setFinishTime(currentTime);
                            currentRunningProcessId = -1;
                            finishedCount++;
                        }
                    }
                }
            } else {
                System.out.println();
                System.out.println("Time " + currentTime + " | No processes are running");
                currentTime++;
            }
        }

        System.out.println();
        System.out.println("Time " + currentTime + " | All processes finished");
        printResults();
    }

    private String queueToString(PriorityQueue<Process> readyQueue) {
        StringBuilder ret = new StringBuilder("[");
        PriorityQueue<Process> temp = new PriorityQueue<>(readyQueue);

        while (!temp.isEmpty()) {
            Process p = temp.poll();

            if (ret.charAt(ret.length() - 1) != '[') {
                ret.append(", ");
            }

            ret.append("P");
            ret.append(p.getId());
            ret.append(" (remaining: ");
            ret.append(p.getRemainingTime());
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
