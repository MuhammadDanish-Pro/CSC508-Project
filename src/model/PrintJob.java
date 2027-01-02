package model;

// One print job record
public class PrintJob {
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

    public String getFileName() {
        return fileName;
    }

    public int getPages() {
        return pages;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return jobId + " | " + studentName + " | " + fileName + " | " + pages + " | " + status;
    }
}