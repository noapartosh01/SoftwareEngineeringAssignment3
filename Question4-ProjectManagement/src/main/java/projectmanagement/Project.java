package projectmanagement;

import java.time.LocalDate;
import java.util.List;

public record Project(
    int id,
    ProjectProposal proposal,
    String proposedBy,
    LocalDate creationDate,
    ProjectStatus status,
    String academicAdviser,
    List<String> studentIds,
    int accessCode
) {
    public Project {
        studentIds = List.copyOf(studentIds);
    }
}