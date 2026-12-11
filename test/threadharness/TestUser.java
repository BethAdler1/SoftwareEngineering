package threadharness;

import java.io.File;
import java.nio.file.Path;

import project.api.DelimiterOptions;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.JobConfigResult;
import project.api.UserComputeEngineAPI;

public class TestUser {
	
	// change the type of this variable to the name you're using for your
	// @NetworkAPI interface; also update the parameter passed to the constructor
	private final UserComputeEngineAPI coordinator;

	public TestUser(UserComputeEngineAPI coordinator) {
		this.coordinator = coordinator;
	}

	public void run(String outputPath) {
		char delimiter = ';';
		String inputPath = "test" + File.separatorChar + "testInputFile.test";
		
		//  Call the appropriate method(s) on the coordinator to get it to 
		// run the compute job specified by inputPath, outputPath, and delimiter

        FileInputSource inputSource = new FileInputSource(Path.of(inputPath));

        FileOutputDestination outputDestination = new FileOutputDestination(Path.of(outputPath));

        DelimiterOptions delimiters = new DelimiterOptions(':', delimiter, false);

        JobConfigResult result = coordinator.configureJob(inputSource, outputDestination, delimiters);

        if (result == null || !result.isSuccessful()) {
            throw new IllegalStateException("Computation job failed.");
        }
	}
}


