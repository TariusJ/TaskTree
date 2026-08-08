import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class TaskManager {
    
    private Task rootTask;
    private Task currentTask;
    private String filePath;

    public Task getRootTask() {return rootTask;}
    public Task getCurrentTask() {return currentTask;}
    public String getFilePath() {return filePath;}

    /*
        Creates a default task, corresponding to the New button.
    */
    public int newTask() {

        currentTask = new Task();
        rootTask = currentTask;
        filePath = null;

        return 0;
    }

    /*
        Loads a task from a given task file's file path.
        Error encoded via int. 
        0 = successful load
        1 = invalid file path
        2 = invalid file format
        3 = task file read faliure
        4 = task class missing
    */
    public int loadTask(String filePath){

        if (filePath == null) {return 1;}

        File file = new File(filePath);
        if ((!file.exists()) || (!file.isFile())) {return 1;}

        try (FileInputStream fileInput = new FileInputStream(file);
            ObjectInputStream objectInput = new ObjectInputStream(fileInput)
            ){

            Object loadedObject = objectInput.readObject();

            if (!(loadedObject instanceof Task)) {
                return 2;
            }

            rootTask = (Task) loadedObject;
            currentTask = rootTask;
            this.filePath = file.getAbsolutePath();

        } catch (IOException e) {
            return 3;

        } catch (ClassNotFoundException e) {

            return 4;
        }

        return 0;
    }

    /*
        Saves a task to the specified file path. 
        error code: 
        0 = successful load
        1 = invalid task tree (empty)
        2 = invalid file path
        3 = file save error
    */
    public int saveTask(String filePath) {

        if (rootTask == null) {
            return 1;
        }

        if (filePath == null || filePath.isBlank()) {
            return 2;
        }

        File file = new File(filePath);

        try (
            FileOutputStream fileOutput = new FileOutputStream(file);
            ObjectOutputStream objectOutput =
                    new ObjectOutputStream(fileOutput)
        ) {
            objectOutput.writeObject(rootTask);
            this.filePath = file.getAbsolutePath();

            return 0;

        } catch (IOException e) {
            return 3;
        }
    }

    /*
        Save a task to the file path it loaded from.
    */
    public int saveTaskToOriginalPath() {
        return saveTask(filePath);
    }

    /*
        Adds a new sub task to the current handled task. 
        returns 0 on success, 1 on faliure (subtask == null)
    */
    public Task addSubTask() {

        if (currentTask == null) {return null;}
        return currentTask.newSubTask();
    }

    /*
        Deletes a sub task from the current handled task.
        returns 0 on success, 1 on faliure.
    */
    public Task deleteSubTask(int index) {

        if (currentTask == null) {return null;}
        return currentTask.deleteSubTask(index);
    }

    /*
        Swaps the currentTask to its parent.
        Returns the parent.
    */
    public Task loadParentClass() {

        if (currentTask == null) {return null;}
        if (currentTask.getParentTask() == null) {return null;}

        currentTask = currentTask.getParentTask();
        return currentTask;
    }

    /*
        Swaps the currentTask to a designated sub task.
        Returns the sub task.
    */
    public Task loadSubTask(int index) {

        if (currentTask == null) {return null;}
        Task subTask = currentTask.getSubTask(index);
        if (subTask == null) {return null;}
        currentTask = subTask;
        return currentTask;
    }

    /*
        Changes the description of currentTask.
        Returns currentTask.
    */
    public Task editTaskDescription(String des) {

        if (currentTask == null) {return null;}
        currentTask.setDescription(des);
        return currentTask;
    }

    /*
        Changes the status of the current task.
        Returns currentTask.
    */
    public Task editTaskStatus(boolean status) {

        if (currentTask == null) {return null;}
        currentTask.setStatus(status);
        return currentTask;
    }
}
