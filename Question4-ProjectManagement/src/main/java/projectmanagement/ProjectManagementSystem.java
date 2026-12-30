package projectmanagement;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class ProjectManagementSystem {

    private final Map<String, String> users = new HashMap<>();
    private final Map<String, String> students = new HashMap<>();
    private final Map<Integer, Project> projects = new HashMap<>();

    private int nextProjectId = 1;
    private int nextAccessCode = 1;
    private LocalDate currentDate;

    public boolean registerUser(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return false;
        }

        return users.putIfAbsent(username, password) == null;
    }

    public boolean registerStudent(String username, String password,
                                   String studentId) {

        if (isBlank(username) || isBlank(password)
                || isBlank(studentId)) {
            return false;
        }

        if (students.containsKey(username)
                || students.containsValue(studentId)) {
            return false;
        }

        if (users.containsKey(username)) {
            if (!authenticate(username, password)) {
                return false;
            }
        } else {
            registerUser(username, password);
        }

        students.put(username, studentId);
        return true;
    }

    public boolean authenticate(String username, String password) {
        return username != null && password != null
                && password.equals(users.get(username));
    }

    public void setCurrentDate(LocalDate date) {
        currentDate = date;
    }

    private LocalDate getCurrentDate() {
        return currentDate != null ? currentDate : LocalDate.now();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public int addProject(String username, String password,
                          ProjectProposal proposal) {

        if (!authenticate(username, password) || proposal == null) {
            return 0;
        }

        if (isBlank(proposal.name())
                || isBlank(proposal.description())
                || isBlank(proposal.firstName())
                || isBlank(proposal.lastName())
                || isBlank(proposal.email())
                || isBlank(proposal.phone())) {
            return 0;
        }

        if (proposal.hours() < 200 || proposal.hours() > 300) {
            return 0;
        }

        LocalDate date = getCurrentDate();

        for (Project existing : projects.values()) {
            if (existing.proposal().name().strip()
                    .equals(proposal.name().strip())
                    && existing.creationDate().getYear() == date.getYear()) {
                return 0;
            }
        }

        int id = nextProjectId++;

        Project project = new Project(
                id, proposal, username, date,
                ProjectStatus.IN_REVIEW,
                null, List.of(), 0
        );

        projects.put(id, project);

        return id;
    }

    public Project getProject(int id) {
        return projects.get(id);
    }

    public int getProjectCount() {
        return projects.size();
    }

    public boolean approveProject(int id, String academicAdviser) {
        Project project = projects.get(id);

        if (project == null
                || project.status() != ProjectStatus.IN_REVIEW) {
            return false;
        }

        if (academicAdviser != null && isBlank(academicAdviser)) {
            return false;
        }

        projects.put(id, new Project(
                project.id(),
                project.proposal(),
                project.proposedBy(),
                project.creationDate(),
                ProjectStatus.APPROVED,
                academicAdviser,
                project.studentIds(),
                project.accessCode()
        ));

        return true;
    }

    public RegistrationResult registerToProject(
            String username, String password, int projectId,
            List<String> studentIds, String academicAdviser) {

        if (!authenticate(username, password)
                || !students.containsKey(username)) {
            return new RegistrationResult(0, "Invalid student login");
        }

        Project project = projects.get(projectId);

        if (project == null) {
            return new RegistrationResult(0, "Project does not exist");
        }

        if (project.status() != ProjectStatus.APPROVED
                || !project.studentIds().isEmpty()) {
            return new RegistrationResult(0, "Project is not available");
        }

        if (studentIds == null || studentIds.size() != 2) {
            return new RegistrationResult(0, "Exactly two students are required");
        }

        String first = studentIds.get(0);
        String second = studentIds.get(1);

        if (isBlank(first) || isBlank(second)
                || first.equals(second)) {
            return new RegistrationResult(0, "Invalid student IDs");
        }

        if (!students.containsValue(first)
                || !students.containsValue(second)) {
            return new RegistrationResult(0, "Students must be registered");
        }

        if (!studentIds.contains(students.get(username))) {
            return new RegistrationResult(0, "Current student must be in the team");
        }

        if (isBlank(academicAdviser)) {
            return new RegistrationResult(0, "Academic adviser is required");
        }

        if (project.academicAdviser() != null
                && !project.academicAdviser().equals(academicAdviser)) {
            return new RegistrationResult(0, "Academic adviser cannot be changed");
        }

        int accessCode = nextAccessCode++;

        projects.put(projectId, new Project(
                project.id(),
                project.proposal(),
                project.proposedBy(),
                project.creationDate(),
                ProjectStatus.IN_PROGRESS,
                academicAdviser,
                studentIds,
                accessCode
        ));

        return new RegistrationResult(accessCode, null);
    }
}