package uk.ac.kent.imogenegenservice.config;

import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.annotation.Configuration;
import uk.ac.kent.imogenegenservice.model.FilterResponse;
import uk.ac.kent.imogenegenservice.model.ImageRequest;

/**
 * Configuration for GraalVM Native Image reflection hints.
 *
 * <p>Registers classes that need reflection access at runtime,
 * particularly for JSON serialization/deserialization.</p>
 */
@Configuration
@RegisterReflectionForBinding({
        ImageRequest.class,
        FilterResponse.class
})
public class NativeImageConfiguration {
}