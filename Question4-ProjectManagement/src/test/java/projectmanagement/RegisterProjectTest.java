package projectmanagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RegisterProjectTest {

    private ProjectManagementSystem system;
    private int projectId;

    @BeforeEach
    void setUp() {
        system = new ProjectManagementSystem();

        system.registerUser("user1", "pass1");

        system.registerStudent("st1", "pass1", "111");
        system.registerStudent("st2", "pass2", "222");
        system.registerStudent("st3", "pass3", "333");
        system.registerStudent("st4", "pass4", "444");

        projectId = createProject("Project A");
        assertTrue(system.approveProject(projectId, null));
    }

    private int createProject(String name) {
        return system.addProject("user1", "pass1",
                new ProjectProposal(
                        name, "Description", 250,
                        "Noa", "Levi", "email", "phone", "Sapir"
                ));
    }

    private void assertRejected(String user, String password,
                                int id, List<String> team,
                                String adviser) {

        Project before = system.getProject(id);

        RegistrationResult result = system.registerToProject(
                user, password, id, team, adviser);

        assertFalse(result.success());
        assertEquals(0, result.accessCode());
        assertNotNull(result.reason());
        assertFalse(result.reason().isBlank());

        assertEquals(before, system.getProject(id));
    }

    @Test
    void testSuccessfulRegistration() {
        RegistrationResult result = system.registerToProject(
                "st1", "pass1", projectId,
                List.of("111", "222"), "Danny");

        assertTrue(result.success());
        assertTrue(result.accessCode() > 0);

        Project project = system.getProject(projectId);

        assertEquals(ProjectStatus.IN_PROGRESS, project.status());
        assertEquals(List.of("111", "222"), project.studentIds());
        assertEquals("Danny", project.academicAdviser());
        assertEquals(result.accessCode(), project.accessCode());
    }

    @Test
    void testInvalidLogin() {
        assertRejected("st1", "wrong", projectId,
                List.of("111", "222"), "Danny");

        assertRejected("user1", "pass1", projectId,
                List.of("111", "222"), "Danny");
    }

    @Test
    void testProjectDoesNotExist() {
        assertRejected("st1", "pass1", 999,
                List.of("111", "222"), "Danny");
    }

    @Test
    void testProjectNotApproved() {
        int pendingId = createProject("Pending Project");

        assertRejected("st1", "pass1", pendingId,
                List.of("111", "222"), "Danny");
    }

    @Test
    void testInvalidTeamSize() {
        assertRejected("st1", "pass1", projectId,
                List.of("111"), "Danny");

        assertRejected("st1", "pass1", projectId,
                List.of("111", "222", "333"), "Danny");

        assertRejected("st1", "pass1", projectId,
                null, "Danny");
    }

    @Test
    void testDuplicateStudents() {
        assertRejected("st1", "pass1", projectId,
                List.of("111", "111"), "Danny");
    }

    @Test
    void testUnregisteredStudent() {
        assertRejected("st1", "pass1", projectId,
                List.of("111", "999"), "Danny");
    }

    @Test
    void testCurrentStudentMissingFromTeam() {
        assertRejected("st1", "pass1", projectId,
                List.of("222", "333"), "Danny");
    }

    @Test
    void testMissingAcademicAdviser() {
        for (String adviser : new String[]{null, "", "   "}) {
            assertRejected("st1", "pass1", projectId,
                    List.of("111", "222"), adviser);
        }
    }

    @Test
    void testCannotChangeExistingAdviser() {
        int id = createProject("Project B");
        system.approveProject(id, "Danny");

        assertRejected("st1", "pass1", id,
                List.of("111", "222"), "David");
    }

    @Test
    void testRegistrationWithExistingAdviser() {
        int id = createProject("Project B");
        system.approveProject(id, "Danny");

        RegistrationResult result = system.registerToProject(
                "st1", "pass1", id,
                List.of("111", "222"), "Danny");

        assertTrue(result.success());
        assertEquals("Danny", system.getProject(id).academicAdviser());
    }

    @Test
    void testCannotRegisterSecondTeam() {
        RegistrationResult first = system.registerToProject(
                "st1", "pass1", projectId,
                List.of("111", "222"), "Danny");

        assertTrue(first.success());

        assertRejected("st3", "pass3", projectId,
                List.of("333", "444"), "Danny");
    }
}
