import java.util.ArrayList;
import java.io.Serializable;

/*
    A task object to represent, by definition, a task. 
    It have the architecture of a tree nodes, contains a parent node,
    and a list of child nodes, called sub tasks. 
    It also contains a string discription of what the task is, a boolean
    status to represent task completion, and a double based percentage
    for representing the portion of sub tasks completed. 
*/
public class Task implements Serializable{

    private Task parentTask;                // Parent task of the task
    private ArrayList<Task> subTasks;       // Child tasks of the task
    private String description;             // String description
    private boolean status;                 // If task complete, true, else false
    private double statusPercentage;        // #complete sub tasks / #total sub tasks

    // For saving task tree as binary. 
    private static final long serialVersionUID = 1L;

    // Constructor for default root class.
        public Task() {

        parentTask = null;
        subTasks = new ArrayList<Task>();
        description = "";
        status = false;
        statusPercentage = 0;
    }
    
    // constructor for sub task, specifying parent. 
    // All Task fields are initialized before registering with the parent.
    @SuppressWarnings("this-escape")
    public Task(Task parentTask) {

        this.parentTask = parentTask;
        subTasks = new ArrayList<Task>();
        description = "";
        status = false;
        statusPercentage = 0;

        if (parentTask != null) {
            parentTask.subTasks.add(this);
            parentTask.updateStatus();
            parentTask.updateStatusPercentage();
            parentTask.updateParentStatus();
        }
    }

    // Getters
    public Task getParentTask() {return parentTask;}
    public ArrayList<Task>getSubTasks(){return new ArrayList<Task>(subTasks);}
    public Task getSubTask(int index) {
        if (index < 0 || index >= subTasks.size()) {return null;}
        return subTasks.get(index);
    }
    public String getDescription() {return description;}
    public boolean getStatus() {return status;}
    public double getStatusPercentage() {return statusPercentage;}

    // Returns deleted element.
    public Task deleteSubTask(int index) {

        if (index < 0 || index >= subTasks.size()) {return null;}

        Task removed = subTasks.remove(index);
        removed.parentTask = null;
        this.updateStatus();
        this.updateStatusPercentage();
        // Update parents on change of completion status.
        this.updateParentStatus();
        return removed;
    }

    /*
        Instantiate and insert a Task object into subTasks;
        returns added element.
    */
    public Task newSubTask() {

        return new Task(this);
    }

    /*
        Description field setter.
    */
    public int setDescription(String description) {

        this.description = description;
        return 0;
    }

    /*
        Marking a task as done/undone subsequently adjusts all sub tasks' status
        Doing so also forces a status and statusPercentage update on the parent class,
        if there is one. 
    */
    public int setStatus(boolean status) {

        this.status = status;
        // Status percentage can be directly updated.
        statusPercentage = status? 1 : 0;
        // Recursively update child status.
        setSubStatus(this, status);
        this.updateParentStatus();
        
        return 0;
    }

    /*
        Recursively updates the status of task's sub tasks.
    */
    private void setSubStatus(Task task, boolean status){

        for (Task subTask : task.subTasks) {

            subTask.status = status;
            subTask.statusPercentage = status? 1 : 0;
            setSubStatus(subTask, status);
        }
    }

    /*
        Update status.
        If task is leaf task: do nothing.
        If task is non-leaf: complete task if all subtasks completed, else false.
        Returns updated status.
    */
   public boolean updateStatus() {

        if (subTasks.isEmpty()) {return status;}

        status = true;
        for (Task subTask : subTasks) {
            if (!subTask.getStatus()) {
                status = false;
                break;
            }
        }
        return status;
   }

    /*
        Updates statusPercentage.
        If task is leaf task (subTask is empty): based on status.
        If task is non-leaf: calculate based on sub task completion rate.  
        returns updated status percentage;
    */
    public double updateStatusPercentage() {

        if (subTasks.isEmpty()) {
            statusPercentage = status? 1 : 0;
            return statusPercentage;
        }

        // skip calculation if already marked as complete;
        if (status) {statusPercentage = 1; return 1;}

        double completed = 0;
        for (Task subTask : subTasks) {
            completed += subTask.getStatusPercentage();
        }
        statusPercentage = completed/subTasks.size();
        return statusPercentage;
    } 

    /*
        Recursively updates the status of all parents. 
    */
    public int updateParentStatus(){

        Task current = this;
        while (current.parentTask != null) {
            current = current.parentTask;
            current.updateStatus();
            current.updateStatusPercentage();
        }
        return 0;
    }
}
