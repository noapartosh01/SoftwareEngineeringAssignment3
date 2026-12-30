package bridgeProject;

import acptTests.auxiliary.DBRegisteredProjectInfo;
import acptTests.auxiliary.DBSuggestedProjectInfo;
import projectmanagement.ProjectManagementSystem;
import projectmanagement.ProjectProposal;
import java.util.Map;

public class RealProjectBridge implements BridgeProject {

    private final ProjectManagementSystem system;
    private final Map<String, String> studentIds;

    public RealProjectBridge(Map<String, String> studentIds) {
        this.system = new ProjectManagementSystem();
        this.studentIds = Map.copyOf(studentIds);
    }

    @Override
    public void registerNewTechnicalAdviser(String user, String password) {
        system.registerUser(user, password);
    }

    @Override
    public void addNewStudent(String user, String password) {
        String studentId = studentIds.get(user);

        if (studentId == null) {
            throw new IllegalArgumentException("Missing student ID");
        }

        system.registerStudent(user, password, studentId);
    }

    @Override
    public int addNewProject(String user, String pass,
                             DBSuggestedProjectInfo info) {

        if (info == null) {
            return 0;
        }

        ProjectProposal proposal = new ProjectProposal(
                info.projectName,
                info.description,
                info.numberOfHours,
                info.firstName,
                info.lastName,
                info.email,
                info.phone,
                info.organization
        );

        return system.addProject(user, pass, proposal);
    }

    @Override
    public int registerToProject(String user, String pass,
                                 DBRegisteredProjectInfo info) {

        if (info == null) {
            return 0;
        }

        return system.registerToProject(
                user, pass,
                info.projectId,
                info.studentList,
                info.academicAdviser
        ).accessCode();
    }

    public boolean approveProjectForTest(int projectId) {
        return system.approveProject(projectId, null);
    }
}
