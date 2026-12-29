import java.util.ArrayList;
import java.util.List;

public class RecordSearcher {

    //Exact match by job ID (returns first match or null if not found)
    public PrintJob searchByJobId(List<PrintJob> jobs, String jobId) {
        if (jobs == null || jobId == null) {
            return null;
        }

        for (int i = 0; i < jobs.size(); i++) {
            PrintJob job = jobs.get(i);
            if (job != null && jobId.equalsIgnoreCase(job.getJobId())) {
                return job;
            }
        }
        return null;
    }

    //Partial/case-insensitive match by file name (returns all matches)
    public List<PrintJob> searchByFileName(List<PrintJob> jobs, String fileName) {
        List<PrintJob> matches = new ArrayList<>();
        if (jobs == null || fileName == null) {
            return matches;
        }

        String query = fileName.toLowerCase();
        for (int i = 0; i < jobs.size(); i++) {
            PrintJob job = jobs.get(i);
            if (job != null && job.getFileName() != null && job.getFileName().toLowerCase().contains(query)) {
                matches.add(job);
            }
        }
        return matches;
    }
}