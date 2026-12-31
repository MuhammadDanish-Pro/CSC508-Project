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
        refreshQueueTable(jobQueue.toList());
        refreshHistoryTable(historyStack.toList());
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // Top Input Form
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

        // Center Tables (Queue + History Stack)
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

        // Bottom Controls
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

        // Button Events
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
            refreshQueueTable(jobQueue.toList());
        });
        btnSave.addActionListener(e -> saveAll());
    }

    private JScrollPane wrapTable(String title, JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder(title));
        return sp;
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

        if (jobQueue.findById(id) != null) {
            JOptionPane.showMessageDialog(this, "Job ID already exists in queue.");
            return;
        }

        PrintJob job = new PrintJob(id, student, file, pages, "Queued");
        jobQueue.enqueue(job);
        saveAll();

        clearInputs();
        refreshQueueTable(jobQueue.toList());
        JOptionPane.showMessageDialog(this, "Print job added to queue.");
    }

    private void printNextJob() {
        if (jobQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No jobs in the queue.");
            return;
        }

        PrintJob job = jobQueue.dequeue();
        job.setStatus("Completed");
        historyStack.push(job);
        saveAll();

        refreshQueueTable(jobQueue.toList());
        refreshHistoryTable(historyStack.toList());
        JOptionPane.showMessageDialog(this, "Completed job: " + job.getJobId() + " (" + job.getFileName() + ")");
    }

    private void undoOrToggleHistory() {
        if (historyStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "History stack is empty.");
            return;
        }

        PrintJob last = historyStack.pop();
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
        refreshQueueTable(jobQueue.toList());
        refreshHistoryTable(historyStack.toList());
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
            refreshQueueTable(jobQueue.toList());
            JOptionPane.showMessageDialog(this, "Deleted job: " + id);
        }
    }

    private void sortByPages() {
        List<PrintJob> list = new ArrayList<>(jobQueue.toList());
        RecordSorter.sortByPages(list);
        refreshQueueTable(list);
    }

    private void sortByStudentName() {
        List<PrintJob> list = new ArrayList<>(jobQueue.toList());
        RecordSorter.sortByStudentName(list);
        refreshQueueTable(list);
    }

    private void searchByJobId() {
        String key = txtSearch.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Job ID to search.");
            return;
        }

        PrintJob found = RecordSearcher.searchByJobId(jobQueue.toList(), key);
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

        List<PrintJob> results = RecordSearcher.searchByFileName(jobQueue.toList(), key);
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