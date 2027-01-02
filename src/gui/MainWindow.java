package gui;

import algo.RecordSearcher;
import algo.RecordSorter;
import ds.HistoryStack;
import ds.JobQueue;
import io.FileManager;
import model.PrintJob;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {
    private final JobQueue jobQueue = new JobQueue();
    private final HistoryStack historyStack = new HistoryStack();

    private JTextField txtJobId, txtStudentName, txtFileName, txtPages, txtSearch;
    private JTable queueTable, historyTable;
    private DefaultTableModel queueModel, historyModel;
    private JLabel lblSummary;

    public MainWindow() {
        setTitle("Campus Print Shop Manager");
        setSize(1020, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        FileManager.loadJobs(jobQueue);
        FileManager.loadHistory(historyStack);

        initUI();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        refreshHistoryTable(toPrintJobList(historyStack.toList(), "HistoryStack"));
        updateSummary();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New Print Job"));

        txtJobId = new JTextField();
        txtStudentName = new JTextField();
        txtFileName = new JTextField();
        txtPages = new JTextField("1");

        formPanel.add(new JLabel("Job ID:"));
        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(new JLabel("File Name:"));
        formPanel.add(new JLabel("Pages:"));

        formPanel.add(txtJobId);
        formPanel.add(txtStudentName);
        formPanel.add(txtFileName);
        formPanel.add(txtPages);

        add(formPanel, BorderLayout.NORTH);

        String[] columns = {"Job ID", "Student Name", "File Name", "Pages", "Cost (RM)", "Status"};

        queueModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        queueTable = new JTable(queueModel);

        historyModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                wrapTable("Print Queue (FIFO)", queueTable),
                wrapTable("Completed / Undone History (Stack)", historyTable)
        );
        splitPane.setDividerLocation(290);
        add(splitPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnEnqueue = new JButton("Add Job");
        JButton btnEdit = new JButton("Edit Job");
        JButton btnPrintNext = new JButton("Print Next");
        JButton btnToggleUndo = new JButton("Undo / Toggle Status");
        JButton btnDelete = new JButton("Delete Job");
        JButton btnSortPages = new JButton("Sort by Pages");
        JButton btnSortName = new JButton("Sort by Student");
        JButton btnSave = new JButton("Save");

        actionPanel.add(btnEnqueue);
        actionPanel.add(btnEdit);
        actionPanel.add(btnPrintNext);
        actionPanel.add(btnToggleUndo);
        actionPanel.add(btnDelete);
        actionPanel.add(btnSortPages);
        actionPanel.add(btnSortName);
        actionPanel.add(btnSave);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        txtSearch = new JTextField(20);
        JButton btnSearchId = new JButton("Search by Job ID");
        JButton btnSearchFile = new JButton("Search by File Name");
        JButton btnSearchStudent = new JButton("Search by Student");
        JButton btnReset = new JButton("Show All");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearchId);
        searchPanel.add(btnSearchFile);
        searchPanel.add(btnSearchStudent);
        searchPanel.add(btnReset);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Shop Summary (RM 0.10 / page)"));
        lblSummary = new JLabel();
        summaryPanel.add(lblSummary);

        bottomPanel.add(actionPanel);
        bottomPanel.add(searchPanel);
        bottomPanel.add(summaryPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        btnEnqueue.addActionListener(e -> addPrintJob());
        btnEdit.addActionListener(e -> editSelectedJob());
        btnPrintNext.addActionListener(e -> printNextJob());
        btnToggleUndo.addActionListener(e -> undoOrToggleHistory());
        btnDelete.addActionListener(e -> deleteSelectedJob());
        btnSortPages.addActionListener(e -> sortByPages());
        btnSortName.addActionListener(e -> sortByStudentName());
        btnSearchId.addActionListener(e -> searchByJobId());
        btnSearchFile.addActionListener(e -> searchByFileName());
        btnSearchStudent.addActionListener(e -> searchByStudentName());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        });
        btnSave.addActionListener(e -> {
            saveAll();
            JOptionPane.showMessageDialog(this, "Records saved to data/records.txt.");
        });
    }

    private JScrollPane wrapTable(String title, JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder(title));
        return sp;
    }

    private PrintJob asPrintJob(Object item, String source) {
        if (item == null) {
            return null;
        }
        if (item instanceof PrintJob) {
            return (PrintJob) item;
        }
        throw new IllegalStateException(source + " returned unexpected type: " + item.getClass().getName());
    }

    private List<PrintJob> toPrintJobList(List<?> rawList, String source) {
        List<PrintJob> result = new ArrayList<>();
        if (rawList == null) {
            return result;
        }
        for (Object item : rawList) {
            PrintJob job = asPrintJob(item, source);
            if (job != null) {
                result.add(job);
            }
        }
        return result;
    }

    private void addPrintJob() {
        String id = txtJobId.getText().trim();
        String student = txtStudentName.getText().trim();
        String file = txtFileName.getText().trim();
        String pagesText = txtPages.getText().trim();

        if (id.isEmpty() || student.isEmpty() || file.isEmpty() || pagesText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        int pages;
        try {
            pages = Integer.parseInt(pagesText);
            if (pages <= 0) {
                JOptionPane.showMessageDialog(this, "Pages must be greater than 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pages must be a valid number.");
            return;
        }

        if (asPrintJob(jobQueue.findById(id), "JobQueue.findById") != null
                || asPrintJob(historyStack.findById(id), "HistoryStack.findById") != null) {
            JOptionPane.showMessageDialog(this, "Job ID already exists in queue or history.");
            return;
        }

        PrintJob job = new PrintJob(id, student, file, pages, "Queued");
        jobQueue.enqueue(job);
        saveAll();

        clearInputs();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        updateSummary();
        JOptionPane.showMessageDialog(this, "Print job added to queue.");
    }

    private void editSelectedJob() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a job in the queue to edit.");
            return;
        }

        String id = String.valueOf(queueModel.getValueAt(row, 0));
        PrintJob job = asPrintJob(jobQueue.findById(id), "JobQueue.findById");
        if (job == null) {
            JOptionPane.showMessageDialog(this, "Selected job was not found in the queue.");
            return;
        }

        JTextField editStudent = new JTextField(job.getStudentName());
        JTextField editFile = new JTextField(job.getFileName());
        JTextField editPages = new JTextField(String.valueOf(job.getPages()));

        JPanel editPanel = new JPanel(new GridLayout(4, 2, 6, 6));
        editPanel.add(new JLabel("Job ID:"));
        editPanel.add(new JLabel(job.getJobId()));
        editPanel.add(new JLabel("Student Name:"));
        editPanel.add(editStudent);
        editPanel.add(new JLabel("File Name:"));
        editPanel.add(editFile);
        editPanel.add(new JLabel("Pages:"));
        editPanel.add(editPages);

        int option = JOptionPane.showConfirmDialog(
                this, editPanel, "Edit Print Job", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String student = editStudent.getText().trim();
        String file = editFile.getText().trim();
        String pagesText = editPages.getText().trim();

        if (student.isEmpty() || file.isEmpty() || pagesText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        int pages;
        try {
            pages = Integer.parseInt(pagesText);
            if (pages <= 0) {
                JOptionPane.showMessageDialog(this, "Pages must be greater than 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pages must be a valid number.");
            return;
        }

        job.setStudentName(student);
        job.setFileName(file);
        job.setPages(pages);

        saveAll();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        updateSummary();
        JOptionPane.showMessageDialog(this, "Updated job: " + id);
    }

    private void printNextJob() {
        if (jobQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No jobs in the queue.");
            return;
        }

        PrintJob job = asPrintJob(jobQueue.dequeue(), "JobQueue.dequeue");
        if (job == null) {
            JOptionPane.showMessageDialog(this, "No jobs in the queue.");
            return;
        }

        job.setStatus("Completed");
        historyStack.push(job);
        saveAll();

        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        refreshHistoryTable(toPrintJobList(historyStack.toList(), "HistoryStack"));
        updateSummary();
        JOptionPane.showMessageDialog(this, "Completed job: " + job.getJobId() + " (" + job.getFileName() + ")");
    }

    private void undoOrToggleHistory() {
        if (historyStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "History stack is empty.");
            return;
        }

        PrintJob last = asPrintJob(historyStack.pop(), "HistoryStack.pop");
        if (last == null) {
            JOptionPane.showMessageDialog(this, "History stack is empty.");
            return;
        }

        if ("Completed".equalsIgnoreCase(last.getStatus())) {
            last.setStatus("Undone");
            historyStack.push(last);
            JOptionPane.showMessageDialog(this, "Marked as Undone: " + last.getJobId());
        } else {
            last.setStatus("Queued");
            jobQueue.enqueue(last);
            JOptionPane.showMessageDialog(this, "Re-queued job: " + last.getJobId());
        }

        saveAll();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        refreshHistoryTable(toPrintJobList(historyStack.toList(), "HistoryStack"));
        updateSummary();
    }

    private void deleteSelectedJob() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a job in the queue first.");
            return;
        }

        String id = String.valueOf(queueModel.getValueAt(row, 0));
        if (jobQueue.removeById(id)) {
            saveAll();
            refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
            updateSummary();
            JOptionPane.showMessageDialog(this, "Deleted job: " + id);
        }
    }

    private void sortByPages() {
        List<PrintJob> list = new ArrayList<>(toPrintJobList(jobQueue.toList(), "JobQueue"));
        RecordSorter.sortByPages(list);
        refreshQueueTable(list);
    }

    private void sortByStudentName() {
        List<PrintJob> list = new ArrayList<>(toPrintJobList(jobQueue.toList(), "JobQueue"));
        RecordSorter.sortByStudentName(list);
        refreshQueueTable(list);
    }

    private void searchByJobId() {
        String key = txtSearch.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Job ID to search.");
            return;
        }

        PrintJob found = RecordSearcher.searchByJobId(toPrintJobList(jobQueue.toList(), "JobQueue"), key);
        List<PrintJob> result = new ArrayList<>();
        if (found != null) {
            result.add(found);
        } else {
            JOptionPane.showMessageDialog(this, "No job found with ID: " + key);
        }
        refreshQueueTable(result);
    }

    private void searchByFileName() {
        String key = txtSearch.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a file name to search.");
            return;
        }

        List<PrintJob> results = RecordSearcher.searchByFileName(toPrintJobList(jobQueue.toList(), "JobQueue"), key);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No file matching: " + key);
        }
        refreshQueueTable(results);
    }

    private void searchByStudentName() {
        String key = txtSearch.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a student name to search.");
            return;
        }

        List<PrintJob> results = RecordSearcher.searchByStudentName(toPrintJobList(jobQueue.toList(), "JobQueue"), key);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student matching: " + key);
        }
        refreshQueueTable(results);
    }

    private void saveAll() {
        FileManager.saveJobs(jobQueue);
        FileManager.saveHistory(historyStack);
    }

    private void updateSummary() {
        List<PrintJob> queuedJobs = toPrintJobList(jobQueue.toList(), "JobQueue");
        List<PrintJob> historyJobs = toPrintJobList(historyStack.toList(), "HistoryStack");

        int queuedPages = 0;
        double queuedCost = 0.0;
        for (PrintJob job : queuedJobs) {
            queuedPages += job.getPages();
            queuedCost += job.getCost();
        }

        int completedJobs = 0;
        double completedRevenue = 0.0;
        for (PrintJob job : historyJobs) {
            if ("Completed".equalsIgnoreCase(job.getStatus())) {
                completedJobs++;
                completedRevenue += job.getCost();
            }
        }

        lblSummary.setText(String.format(
                "Queued Jobs: %d  |  Queued Pages: %d  |  Est. Queue Cost: RM %.2f  |  Completed Jobs: %d  |  Completed Revenue: RM %.2f",
                queuedJobs.size(), queuedPages, queuedCost, completedJobs, completedRevenue
        ));
    }

    private void refreshQueueTable(List<PrintJob> list) {
        queueModel.setRowCount(0);
        for (PrintJob job : list) {
            queueModel.addRow(new Object[]{
                    job.getJobId(),
                    job.getStudentName(),
                    job.getFileName(),
                    job.getPages(),
                    String.format("%.2f", job.getCost()),
                    job.getStatus()
            });
        }
    }

    private void refreshHistoryTable(List<PrintJob> list) {
        historyModel.setRowCount(0);
        for (PrintJob job : list) {
            historyModel.addRow(new Object[]{
                    job.getJobId(),
                    job.getStudentName(),
                    job.getFileName(),
                    job.getPages(),
                    String.format("%.2f", job.getCost()),
                    job.getStatus()
            });
        }
    }

    private void clearInputs() {
        txtJobId.setText("");
        txtStudentName.setText("");
        txtFileName.setText("");
        txtPages.setText("1");
    }
}
