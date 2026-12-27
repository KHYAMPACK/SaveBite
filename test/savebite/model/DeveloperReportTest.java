package savebite.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DeveloperReportTest {

    @Developer(name = "Test Person", studentId = "12345678")
    private static class Marked {
    }

    private static class Unmarked {
    }

    @Test
    void testWithAnnotation() {
        assertEquals("Marked - written by Test Person (12345678)", DeveloperReport.build(Marked.class));
    }

    @Test
    void testNoAnnotation() {
        assertEquals("Unmarked - no developer", DeveloperReport.build(Unmarked.class));
    }

    @Test
    void testTwoClasses() {
        assertEquals("Marked - written by Test Person (12345678)\nUnmarked - no developer",
                DeveloperReport.build(Marked.class, Unmarked.class));
    }
}
