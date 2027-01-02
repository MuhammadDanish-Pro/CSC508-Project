package model;

// One print job record
public class PrintJob {
    public static final double RATE_PER_PAGE = 0.10;

    private String jobId;
    private String studentName;
    private String fileName;
    private int pages;
    private String status;   // "Queued", "Completed" or "Undone"

    public PrintJob(String jobId, String studentName, String fileName, int pages, String status) {
        this.jobId = jobId;
        this.studentName = studentName;
        this.fileName = fileName;
        this.pages = pages;
        this.status = status;
    }

    public String getJobId() {
        return jobId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getCost() {
        return pages * RATE_PER_PAGE;
    }

    @Override
    public String toString() {
        return jobId + " | " + studentName + " | " + fileName + " | " + pages + " | " + status;
    }
}
