import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;


//TaskDisplayGUI
//Swing frontend for Tasktree.
 
public class TaskDisplayGUI extends JFrame 
{
    private final TaskManager taskManager = new TaskManager();

    //north panel
    private JButton btnNew;
    private JButton btnSave;
    private JButton btnLoad;
    private JButton btnUp;

    //center panel
    private JLabel lblBreadcrumb;
    private JTextArea txtDescription;
    private JButton btnUpdateDescription;
    private JProgressBar progressBar;
    private JCheckBox chkStatus;

    //south panel
    private JList<Task> subTaskList;
    private DefaultListModel<Task> listModel;
    private JButton btnAddSubTask;
    private JButton btnDeleteSubTask;
    private JButton btnOpenSubTask;

    public TaskDisplayGUI() 
    {
        super("Tasktree");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 560);
        setLocationRelativeTo(null); //centers window

        setLayout(new BorderLayout());
        add(buildNorthPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildSouthPanel(), BorderLayout.SOUTH);

        wireActions(); 
        refreshDisplay();
    }

    //panels
    private JPanel buildNorthPanel() 
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnNew = new JButton("New Tree");
        btnSave = new JButton("Save (.ttr)");
        btnLoad = new JButton("Load (.ttr)");
        btnUp = new JButton("<-- Up to Parent");

        panel.add(btnNew);
        panel.add(btnSave);
        panel.add(btnLoad);
        panel.add(btnUp);
        return panel;
    }

    private JPanel buildCenterPanel() 
    {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        //constraint object for formatting
        GridBagConstraints gbc = new GridBagConstraints(); 
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; 
        gbc.gridwidth = 2;

        //breadcrumb
        lblBreadcrumb = new JLabel("Root");
        lblBreadcrumb.setFont(lblBreadcrumb.getFont().deriveFont(Font.BOLD));
        gbc.gridy = 0;
        panel.add(lblBreadcrumb, gbc);

        //description textbox
        JPanel descRow = new JPanel(new BorderLayout(6, 0));
        txtDescription = new JTextArea(3, 30);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        //scroll bar
        JScrollPane descScroll = new JScrollPane(txtDescription);
        btnUpdateDescription = new JButton("Update Description");
        descRow.add(descScroll, BorderLayout.CENTER);
        descRow.add(btnUpdateDescription, BorderLayout.EAST);
        gbc.gridy = 1;
        panel.add(descRow, gbc);

        //progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        gbc.gridy = 2;
        panel.add(progressBar, gbc);

        //check box
        chkStatus = new JCheckBox("Mark Task Finished");
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(chkStatus, gbc);

        return panel;
    }

    private JPanel buildSouthPanel() 
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        listModel = new DefaultListModel<>(); //list for Task objects
        subTaskList = new JList<>(listModel); //visual for list
        subTaskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subTaskList.setCellRenderer(new TaskCellRenderer()); //formats objects
        
        //scroll bar
        JScrollPane listScroll = new JScrollPane(subTaskList);
        listScroll.setPreferredSize(new Dimension(400, 180));
        panel.add(listScroll, BorderLayout.CENTER);

        //buttons for operations
        JPanel buttonCol = new JPanel();
        buttonCol.setLayout(new BoxLayout(buttonCol, BoxLayout.Y_AXIS));
        btnAddSubTask = new JButton("+ Add Sub-Task");
        btnDeleteSubTask = new JButton("- Delete Sub-Task");
        btnOpenSubTask = new JButton("> Open Sub-Task");

        //format each button
        for (JButton b : new JButton[]{btnAddSubTask, btnDeleteSubTask, btnOpenSubTask}) 
        {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height));
            buttonCol.add(b);
            buttonCol.add(Box.createVerticalStrut(6));
        }
        panel.add(buttonCol, BorderLayout.EAST);

        return panel;
    }

    //overrides default renderer
    private static class TaskCellRenderer extends DefaultListCellRenderer 
    {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                        boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Task) 
                {
                Task t = (Task) value;
                t.updateStatusPercentage();
                int pct = (int) Math.round(t.getStatusPercentage() * 100);
                String label = (t.getDescription() == null || t.getDescription().isBlank())
                        ? "(untitled)" : t.getDescription();
                String suffix = t.getStatus() ? " \u2713" : "";
                setText(label + " (" + pct + "%)" + suffix);
            }
            return this;
        }
    }

    //gives actions to buttons
    private void wireActions() 
    {
        btnNew.addActionListener(e -> onNewTree());
        btnSave.addActionListener(e -> onSaveTree());
        btnLoad.addActionListener(e -> onLoadTree());
        btnUp.addActionListener(e -> onUp());
        btnUpdateDescription.addActionListener(e -> onUpdateDescription());
        chkStatus.addActionListener(e -> onToggleStatus());
        btnAddSubTask.addActionListener(e -> onAddSubTask());
        btnDeleteSubTask.addActionListener(e -> onDeleteSubTask());
        btnOpenSubTask.addActionListener(e -> onOpenSubTask());
    }

    //action handlers

    //new task
    private void onNewTree() {
        String name = JOptionPane.showInputDialog(this, "Name for the root task:", "New Task Tree",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) //cancelled
            return; 
        taskManager.newTask();
        taskManager.editTaskDescription(name);
        refreshDisplay();
    }

    private void onSaveTree() 
    {
        //tree is empty
        if (taskManager.getRootTask() == null) 
        {
            JOptionPane.showMessageDialog(this, "There is no task tree to save yet.",
                    "Nothing to Save", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("TaskTree Files (*.ttr)", "ttr"));
        if (taskManager.getFilePath() != null) 
            chooser.setSelectedFile(new File(taskManager.getFilePath()));
        
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) 
            return;

        File file = chooser.getSelectedFile();
        String path = file.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".ttr")) //adds .ttr if not there already
            path = path + ".ttr";
        

        int code = taskManager.saveTask(path);
        if (code != 0) 
        {
            JOptionPane.showMessageDialog(this, describeSaveError(code),
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
        } 
        else 
        {
            JOptionPane.showMessageDialog(this, "Saved to " + path,
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);
        }

        refreshDisplay();
    }

    private void onLoadTree() 
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("TaskTree Files (*.ttr)", "ttr"));
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) 
            return;

        String path = chooser.getSelectedFile().getAbsolutePath();
        int code = taskManager.loadTask(path);
        if (code != 0) 
        {
            JOptionPane.showMessageDialog(this, describeLoadError(code),
                    "Load Failed", JOptionPane.ERROR_MESSAGE);
        }

        refreshDisplay();
    }

    private void onUp() 
    {
        taskManager.loadParentClass();
        refreshDisplay();
    }

    private void onUpdateDescription() 
    {
        if (taskManager.getCurrentTask() == null) 
            return;
        String text = txtDescription.getText();
        taskManager.editTaskDescription(text);
        refreshDisplay();
    }

    private void onToggleStatus() 
    {
        //checkbox only enabled for leaf tasks
        //so this only works for tasks with no sub-tasks

        Task current = taskManager.getCurrentTask();
        if (current == null) 
            return;
        
        taskManager.editTaskStatus(chkStatus.isSelected());
        refreshDisplay();
    }

    private void onAddSubTask() 
    {
        if (taskManager.getCurrentTask() == null) 
        {
            JOptionPane.showMessageDialog(this, "Create or load a task tree first.",
                    "No Active Tree", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Sub-task name:", "New Sub-Task",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) //cancelled
            return; 

        Task newSub = taskManager.addSubTask();
        if (newSub != null) 
            newSub.setDescription(name);
        
        refreshDisplay();
    }

    private void onDeleteSubTask() 
    {
        int index = subTaskList.getSelectedIndex();
        if (index < 0) 
        {
            JOptionPane.showMessageDialog(this, "Select a sub-task to delete first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete the selected sub-task and everything under it?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) 
            return;

        taskManager.deleteSubTask(index);
        refreshDisplay();
    }

    private void onOpenSubTask() 
    {
        int index = subTaskList.getSelectedIndex();
        if (index < 0) 
        {
            JOptionPane.showMessageDialog(this, "Select a sub-task to open first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        taskManager.loadSubTask(index);
        refreshDisplay();
    }

    //central refresh
    private void refreshDisplay() 
    {
        Task current = taskManager.getCurrentTask();
        boolean hasTree = (current != null);

        //prevents user from clicking buttons if there's no tree
        btnSave.setEnabled(hasTree);
        txtDescription.setEnabled(hasTree);
        btnUpdateDescription.setEnabled(hasTree);
        chkStatus.setEnabled(false);
        btnAddSubTask.setEnabled(hasTree);
        btnDeleteSubTask.setEnabled(hasTree);
        btnOpenSubTask.setEnabled(hasTree);
        btnUp.setEnabled(false);

        if (!hasTree) 
        {
            lblBreadcrumb.setText("(no task tree loaded — use New Tree or Load)");
            txtDescription.setText("");
            progressBar.setValue(0);
            progressBar.setString("0% Finished");
            chkStatus.setSelected(false);
            listModel.clear();
            return;
        }

        //description
        txtDescription.setText(current.getDescription());

        //recalculate progress
        current.updateStatusPercentage();
        int pct = (int) Math.round(current.getStatusPercentage() * 100);
        progressBar.setValue(pct);
        progressBar.setString(pct + "% Finished");

        //check if leaf
        boolean isLeaf = current.getSubTasks().isEmpty();
        chkStatus.setEnabled(isLeaf);
        chkStatus.setSelected(isLeaf ? current.getStatus() : pct == 100); //toggles if leaf
                                                                          //if not, check only if 
                                                                          //percentage is 100

        //navigation
        boolean atRoot = (current == taskManager.getRootTask());
        btnUp.setEnabled(!atRoot);

        //lists the subtasks
        listModel.clear();
        for (Task sub : current.getSubTasks()) 
            listModel.addElement(sub);
        
        //breadcrumb
        lblBreadcrumb.setText(buildBreadcrumbPath(current));
    }

    //walks from current task up to root
    private String buildBreadcrumbPath(Task task) 
    {
        StringBuilder sb = new StringBuilder();
        java.util.List<String> parts = new java.util.ArrayList<>();
        Task cursor = task;

        while (cursor != null) 
        {
            String d = cursor.getDescription();
            parts.add(0, (d == null || d.isBlank()) ? "(untitled)" : d); //reverses order
            cursor = cursor.getParentTask();
        }

        for (int i = 0; i < parts.size(); i++) 
        {
            if (i > 0) 
                sb.append(" / ");
            sb.append(parts.get(i));
        }

        return sb.toString();
    }

    private String describeSaveError(int code) 
    {
        switch (code) 
        {
            case 1: return "There is no task tree to save.";
            case 2: return "The file path was invalid.";
            case 3: return "The file could not be written to disk.";
            default: return "Unknown save error (code " + code + ").";
        }
    }

    private String describeLoadError(int code) 
    {
        switch (code) 
        {
            case 1: return "The file path was invalid or the file does not exist.";
            case 2: return "The file did not contain a valid Task object.";
            case 3: return "The file could not be read.";
            case 4: return "The Task class definition could not be found.";
            default: return "Unknown load error (code " + code + ").";
        }
    }

    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> {
            TaskDisplayGUI gui = new TaskDisplayGUI();
            gui.setVisible(true);
        });
    }
}