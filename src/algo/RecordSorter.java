package algo;

import model.PrintJob;

import java.util.ArrayList;
import java.util.List;

//Using Merge Sort - O(n log n) time complexity and stable (preserves FIFO order on ties)
public class RecordSorter {

    private enum SortKey {
        PAGES,
        STUDENT_NAME
    }

    //Sorts print jobs in ascending order by page count
    public static void sortByPages(List<PrintJob> list) {
        if (list == null || list.size() <= 1) {
            return;
        }
        List<PrintJob> sorted = mergeSort(list, SortKey.PAGES);
        list.clear();
        list.addAll(sorted);
    }

    //Sorts print jobs alphabetically (A-Z, case-insensitive) by student name
    public static void sortByStudentName(List<PrintJob> list) {
        if (list == null || list.size() <= 1) {
            return;
        }
        List<PrintJob> sorted = mergeSort(list, SortKey.STUDENT_NAME);
        list.clear();
        list.addAll(sorted);
    }

    //Divide: recursively splits the list into left and right halves
    private static List<PrintJob> mergeSort(List<PrintJob> list, SortKey key) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<PrintJob> left = new ArrayList<>(list.subList(0, mid));
        List<PrintJob> right = new ArrayList<>(list.subList(mid, list.size()));

        left = mergeSort(left, key);
        right = mergeSort(right, key);

        return merge(left, right, key);
    }

    //Conquer: merges two sorted sublists into one sorted list
    private static List<PrintJob> merge(List<PrintJob> left, List<PrintJob> right, SortKey key) {
        List<PrintJob> merged = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            // Using <= keeps the sort stable (preserves original FIFO order for equal values)
            if (compare(left.get(i), right.get(j), key) <= 0) {
                merged.add(left.get(i));
                i++;
            } else {
                merged.add(right.get(j));
                j++;
            }
        }

        while (i < left.size()) {
            merged.add(left.get(i));
            i++;
        }

        while (j < right.size()) {
            merged.add(right.get(j));
            j++;
        }

        return merged;
    }

    //Compares two PrintJob objects based on the selected sorting criterion
    private static int compare(PrintJob a, PrintJob b, SortKey key) {
        if (key == SortKey.PAGES) {
            return Integer.compare(a.getPages(), b.getPages());
        } else {
            String nameA = (a.getStudentName() == null) ? "" : a.getStudentName();
            String nameB = (b.getStudentName() == null) ? "" : b.getStudentName();
            return nameA.compareToIgnoreCase(nameB);
        }
    }
}
