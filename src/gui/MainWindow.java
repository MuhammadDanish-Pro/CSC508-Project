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

    public MainWindow() {
        setTitle("Campus Print Shop Manager");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        FileManager.loadJobs(jobQueue);
        FileManager.loadHistory(historyStack);

        initUI();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        refreshHistoryTable(toPrintJobList(historyStack.toList(), "HistoryStack"));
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

        queueModel = new DefaultTableModel(
                new String[]{"Job ID", "Student Name", "File Name", "Pages", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        queueTable = new JTable(queueModel);

        historyModel = new DefaultTableModel(
                new String[]{"Job ID", "Student Name", "File Name", "Pages", "Status"}, 0
        ) {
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

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnEnqueue = new JButton("Add Job");
        JButton btnPrintNext = new JButton("Print Next");
        JButton btnToggleUndo = new JButton("Undo / Toggle Status");
        JButton btnDelete = new JButton("Delete Job");
        JButton btnSortPages = new JButton("Sort by Pages");
        JButton btnSortName = new JButton("Sort by Student");
        JButton btnSave = new JButton("Save");

        actionPanel.add(btnEnqueue);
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
        JButton btnReset = new JButton("Show All");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearchId);
        searchPanel.add(btnSearchFile);
        searchPanel.add(btnReset);

        bottomPanel.add(actionPanel);
        bottomPanel.add(searchPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        btnEnqueue.addActionListener(e -> addPrintJob());
        btnPrintNext.addActionListener(e -> printNextJob());
        btnToggleUndo.addActionListener(e -> undoOrToggleHistory());
        btnDelete.addActionListener(e -> deleteSelectedJob());
        btnSortPages.addActionListener(e -> sortByPages());
        btnSortName.addActionListener(e -> sortByStudentName());
        btnSearchId.addActionListener(e -> searchByJobId());
        btnSearchFile.addActionListener(e -> searchByFileName());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        });
        btnSave.addActionListener(e -> saveAll());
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

        if (asPrintJob(jobQueue.findById(id), "JobQueue.findById") != null) {
            JOptionPane.showMessageDialog(this, "Job ID already exists in queue.");
            return;
        }

        PrintJob job = new PrintJob(id, student, file, pages, "Queued");
        jobQueue.enqueue(job);
        saveAll();

        clearInputs();
        refreshQueueTable(toPrintJobList(jobQueue.toList(), "JobQueue"));
        JOptionPane.showMessageDialog(this, "Print job added to queue.");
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

    private void saveAll() {
        FileManager.saveJobs(jobQueue);
        FileManager.saveHistory(historyStack);
    }

    private void refreshQueueTable(List<PrintJob> list) {
        queueModel.setRowCount(0);
        for (PrintJob job : list) {
            queueModel.addRow(new Object[]{
                    job.getJobId(),
                    job.getStudentName(),
                    job.getFileName(),
                    job.getPages(),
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