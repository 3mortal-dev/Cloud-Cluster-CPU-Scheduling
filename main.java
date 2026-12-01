
// import java.util.ArrayList;
// import java.util.Scanner;

// public class main {

//     /*
        
//         main -> input, output & create 

//         process stores :
//             1. ID
//             2. Arrival Time
//             3. Burst Time
//             4. Waiting Time
//             5. Remaining Time
//             6. Initial Priority
//             7. Current Priority

//         Schedular 
//             1. SJF
//             2. ACS
        
//      */
//     public static void main(String[] args) {
//         Scanner scanner = new Scanner(System.in);

//         System.out.println("Choose one of the following scheduling algorithms:");
//         System.out.println("1. Preemptive Shortest Job First (SJF).");
//         System.out.println("2. Adaptive Container Scheduler (ACS).");
//         String algorithm = scanner.nextLine();

//         while (!algorithm.equals("1") && !algorithm.equals("2")) {
//             System.out.println("Invalid choice. Please select a valid scheduling algorithm.");
//             algorithm = scanner.nextLine();
//         }

//         if (algorithm.equals("1")) {
//             System.out.println();
//             System.out.print("Enter the number of processes: ");

//             int processesCount = scanner.nextInt();
//             ArrayList<Process> processList = new ArrayList<>();

//             for (int i = 1; i <= processesCount; i++) {
//                 System.out.println();
//                 System.out.println("Enter details for Process " + i + ":");
//                 System.out.print("Arrival Time: ");

//                 int arrivalTime = scanner.nextInt();
//                 System.out.print("Burst Time: ");

//                 int burstTime = scanner.nextInt();
//                 Process process = new Process(i, arrivalTime, burstTime, 0); // Initial priority is set to 0 for SJF

//                 processList.add(process);
//             }

//             System.out.println();
//             System.out.print("Enter the context switching time: ");
//             int contextSwitchingTime = scanner.nextInt();

//             SJF sjf = new SJF(processList, contextSwitchingTime);
//             sjf.run();

//         } else if (algorithm.equals("2")) {
//             System.out.println();
//             System.out.print("Enter the number of processes: ");

//             int processesCount = scanner.nextInt();
//             ArrayList<Process> processList = new ArrayList<>();

//             for (int i = 1; i <= processesCount; i++) {
//                 System.out.println();
//                 System.out.println("Enter details for Process " + i + ":");
//                 System.out.print("Arrival Time: ");

//                 int arrivalTime = scanner.nextInt();
//                 System.out.print("Burst Time: ");

//                 int burstTime = scanner.nextInt();
//                 System.out.print("Initial Priority: ");

//                 int initialPriority = scanner.nextInt();
//                 Process process = new Process(i, arrivalTime, burstTime, initialPriority);
//                 processList.add(process);
//             }

//             System.out.println();
//             System.out.print("Enter the quantum time: ");
//             int quantumTime = scanner.nextInt();

//             System.out.print("Enter the context switching time: ");
//             int contextSwitchingTime = scanner.nextInt();

//             ACS acs = new ACS(processList, quantumTime, contextSwitchingTime);
//             acs.run();
//         }

//         scanner.close();
//     }
// }
