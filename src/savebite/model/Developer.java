package savebite.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for the developer of a class.
 */
@Developer(name = "Mert", studentId = "22503239")
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Developer {

    /**
     * Name of the developer.
     *
     * @return the name
     */
    String name();

    /**
     * Student id of the developer.
     *
     * @return the id
     */
    String studentId();
}
