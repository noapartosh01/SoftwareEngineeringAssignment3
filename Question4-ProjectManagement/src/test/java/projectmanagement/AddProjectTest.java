package projectmanagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class AddProjectTest {

    private ProjectManagementSystem system;

    @BeforeEach
    void setUp() {
        system = new ProjectManagementSystem();
        system.registerUser("user1", "pass1");
        system.registerUser("user2", "pass2");
        system.setCurrentDate(LocalDate.of(2026, 12, 30));
    }

    private ProjectProposal proposal(String name, int hours,
                                     String organization) {
        return new ProjectProposal(
                name, "Project description", hours,
                "Noa", "Levi", "noa@example.com",
                "0501234567", organization
        );
    }

    @Test
    void testSuccessfulAddition() {
        int id = system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir"));

        assertTrue(id > 0);
        assertEquals(1, system.getProjectCount());
        assertEquals(ProjectStatus.IN_REVIEW,
                system.getProject(id).status());
        assertEquals(LocalDate.of(2026, 12, 30),
                system.getProject(id).creationDate());
    }

    @Test
    void testUniqueProjectIds() {
        int id1 = system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir"));

        int id2 = system.addProject("user1", "pass1",
                proposal("Project B", 250, "Sapir"));

        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertNotEquals(id1, id2);
    }

    @Test
    void testInvalidAuthentication() {
        assertEquals(0, system.addProject("unknown", "pass1",
                proposal("Project A", 250, "Sapir")));

        assertEquals(0, system.addProject("user1", "wrong",
                proposal("Project A", 250, "Sapir")));

        assertEquals(0, system.getProjectCount());
    }

    @Test
    void testRequiredFields() {
        for (String value : new String[]{null, "", "   "}) {
            ProjectProposal[] invalidProposals = {
                new ProjectProposal(value, "Desc", 250,
                        "Noa", "Levi", "email", "phone", null),
                new ProjectProposal("A", value, 250,
                        "Noa", "Levi", "email", "phone", null),
                new ProjectProposal("A", "Desc", 250,
                        value, "Levi", "email", "phone", null),
                new ProjectProposal("A", "Desc", 250,
                        "Noa", value, "email", "phone", null),
                new ProjectProposal("A", "Desc", 250,
                        "Noa", "Levi", value, "phone", null),
                new ProjectProposal("A", "Desc", 250,
                        "Noa", "Levi", "email", value, null)
            };

            for (ProjectProposal p : invalidProposals) {
                assertEquals(0, system.addProject("user1", "pass1", p));
            }
        }

        assertEquals(0, system.getProjectCount());
    }

    @Test
    void testHoursBoundaries() {
        assertEquals(0, system.addProject("user1", "pass1",
                proposal("A", 199, "Sapir")));

        assertTrue(system.addProject("user1", "pass1",
                proposal("B", 200, "Sapir")) > 0);

        assertTrue(system.addProject("user1", "pass1",
                proposal("C", 300, "Sapir")) > 0);

        assertEquals(0, system.addProject("user1", "pass1",
                proposal("D", 301, "Sapir")));

        assertEquals(2, system.getProjectCount());
    }

    @Test
    void testOptionalOrganization() {
        assertTrue(system.addProject("user1", "pass1",
                proposal("A", 250, null)) > 0);

        assertTrue(system.addProject("user1", "pass1",
                proposal("B", 250, "")) > 0);

        assertTrue(system.addProject("user1", "pass1",
                proposal("C", 250, "   ")) > 0);
    }

    @Test
    void testDuplicateNameInSameYear() {
        assertTrue(system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir")) > 0);

        assertEquals(0, system.addProject("user2", "pass2",
                proposal(" Project A ", 250, "IBM")));

        assertEquals(1, system.getProjectCount());
    }

    @Test
    void testSameNameInDifferentYears() {
        assertTrue(system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir")) > 0);

        system.setCurrentDate(LocalDate.of(2027, 1, 1));

        assertTrue(system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir")) > 0);
    }

    @Test
    void testCaseSensitiveNames() {
        assertTrue(system.addProject("user1", "pass1",
                proposal("Project A", 250, "Sapir")) > 0);

        assertTrue(system.addProject("user1", "pass1",
                proposal("project a", 250, "Sapir")) > 0);
    }
}