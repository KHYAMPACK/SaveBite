package savebite.model;

/**
 * Makes the text for the about window.
 */
@Developer(name = "Mert", studentId = "22503239")
public final class DeveloperReport {

    private DeveloperReport() {
    }

    /**
     * Returns one line for each class with its developer.
     *
     * @param classes classes to report
     * @return the report text
     */
    public static String build(Class<?>... classes) {
        StringBuilder report = new StringBuilder();
        for (Class<?> c : classes) {
            if (report.length() > 0) {
                report.append("\n");
            }
            Developer developer = c.getAnnotation(Developer.class);
            if (developer == null) {
                report.append(c.getSimpleName()).append(" - no developer");
            } else {
                report.append(c.getSimpleName()).append(" - written by ")
                        .append(developer.name()).append(" (").append(developer.studentId()).append(")");
            }
        }
        return report.toString();
    }
}
