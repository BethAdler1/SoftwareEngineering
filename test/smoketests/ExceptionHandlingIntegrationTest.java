
package smoketests;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.JobConfigResult;
import project.api.impl.ComputationImpl;
import project.api.impl.DataStorageImpl;
import project.api.impl.UserComputeEngineImpl;

class ExceptionHandlingIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void testComputationExceptionIsHandledAcrossComponents() throws IOException {

        //  input file containing an invalid trial count
        Path inputPath = tempDir.resolve("input.txt");
        Files.writeString(inputPath, "0");

        Path outputPath = tempDir.resolve("output.txt");

        // Instantiating the actual components
        DataStorageImpl dataStorage = new DataStorageImpl();
        ComputationImpl computation = new ComputationImpl();

        UserComputeEngineImpl engine =
                new UserComputeEngineImpl(dataStorage, computation);

        // Running the complete workflow
        // !!No exception should escape the component boundary
        JobConfigResult result = assertDoesNotThrow(
                () -> engine.configureJob(
                        new FileInputSource(inputPath),
                        new FileOutputDestination(outputPath),
                        null
                )
        );

        // The computation should fail and the coordinator shouldd communicate that failure through its return value
        assertFalse(result.isSuccessful());

        // Failed computations should not produce an output file.
        assertFalse(Files.exists(outputPath));
    }
}
