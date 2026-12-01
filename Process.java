public class Process {

    /*
    
    process stores :
        1. ID
        2. Arrival Time
        3. Burst Time
        4. Waiting Time
        5. Remaining Time
        6. Initial Priority
        7. Current Priority


     */
 /* 
        Waiting time = time from arrival till now - working time
        = current time - arrival time - (burst time - remaining time) 
     */
    private Integer id;
    private Integer arrivalTime;
    private Integer burstTime;
    private Integer initialPriority;
    private Integer remainingTime;
    private Integer currentPriority;
    private Integer finishTime;

    public Process(int id, int arrivalTime, int burstTime, int priority) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.initialPriority = priority;
        this.currentPriority = priority;
        this.finishTime = null;
    }

    // Getters and Setters for the attributes
    public Integer getId() {
        return id;
    }

    public Integer getArrivalTime() {
        return arrivalTime;
    }

    public Integer getBurstTime() {
        return burstTime;
    }

    public Integer getInitialPriority() {
        return initialPriority;
    }

    public Integer getRemainingTime() {
        return remainingTime;
    }

    public Integer getCurrentPriority() {
        return currentPriority;
    }

    public Integer getFinishTime() {
        return finishTime;
    }

    public Integer getWaitingTime() {
        return finishTime - arrivalTime - burstTime;
    }

    public Integer getTurnaroundTime() {
        return getWaitingTime() + burstTime;
    }

    public void setRemainingTime(Integer remainingTime) {
        this.remainingTime = remainingTime;
    }

    public void setCurrentPriority(int currentPriority) {
        this.currentPriority = currentPriority;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public void decrementRemainingTime() {
        if (remainingTime > 0) {
            remainingTime--;
        }
    }
}
