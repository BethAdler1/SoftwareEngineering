package threadharness;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import project.api.DataStorageAPI;
import project.api.ComputationAPI;
import project.api.UserComputeEngineAPI;
import project.api.impl.UserComputeEngineImpl;
import project.api.impl.UserComputeEngineMultiThreadedImpl;
import project.api.impl.DataStorageImpl;
import project.api.impl.ComputationImpl;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestMultiUser {


	// change the type of this variable to the name you're using for your @NetworkAPI
	// interface
	private UserComputeEngineAPI coordinator;
	
	@BeforeEach
	public void initializeComputeEngine() {
		// create an instance of the implementation of your @NetworkAPI; this is the component
		DataStorageAPI dataStorage = new DataStorageImpl();
		// that the user will make requests to
		ComputationAPI computationEngine = new ComputationImpl();
		// Store it in the 'coordinator' instance variable
		coordinator = new UserComputeEngineMultiThreadedImpl(dataStorage, computationEngine);
	}

	@Test
	public void compareMultiAndSingleThreaded() throws Exception {
		int nthreads = 4;
		List<TestUser> testUsers = new ArrayList<>();
		for (int i = 0; i < nthreads; i++) {
			testUsers.add(new TestUser(coordinator));
		}
		
		// Run single threaded
		String singleThreadFilePrefix = "testMultiUser.compareMultiAndSingleThreaded.test.singleThreadOut.tmp";
		for (int i = 0; i < nthreads; i++) {
			File singleThreadedOut = 
					new File(singleThreadFilePrefix + i);
			//singleThreadedOut.deleteOnExit();
			testUsers.get(i).run(singleThreadedOut.getCanonicalPath());
		}
		
		// Run multi threaded
		ExecutorService threadPool = Executors.newCachedThreadPool();
		List<Future<?>> results = new ArrayList<>();
		String multiThreadFilePrefix = "testMultiUser.compareMultiAndSingleThreaded.test.multiThreadOut.tmp";
		for (int i = 0; i < nthreads; i++) {
			File multiThreadedOut = 
					new File(multiThreadFilePrefix + i);
		//	multiThreadedOut.deleteOnExit();
			String multiThreadOutputPath = multiThreadedOut.getCanonicalPath();
			TestUser testUser = testUsers.get(i);
			results.add(threadPool.submit(() -> testUser.run(multiThreadOutputPath)));
		}
		
		results.forEach(future -> {
			try {
				future.get();
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
		threadPool.shutdown();
		
		
		// Check that the output is the same for multi-threaded and single-threaded
		List<String> singleThreaded = loadAllOutput(singleThreadFilePrefix, nthreads);
		List<String> multiThreaded = loadAllOutput(multiThreadFilePrefix, nthreads);
		Assertions.assertEquals(singleThreaded, multiThreaded);
	}

	private List<String> loadAllOutput(String prefix, int nthreads) throws IOException {
		List<String> result = new ArrayList<>();


    List<Integer> expectedInputs = List.of(1, 15, 10, 5, 2, 3, 8);

		for (int i = 0; i < nthreads; i++) {
			File outputFile = new File(prefix + i);
						
        // Verify that the output file was actually created
        Assertions.assertTrue(outputFile.exists(),
                "Output file was not created: " + outputFile.getAbsolutePath());

        List<String> outputLines = Files.readAllLines(outputFile.toPath());

        // Verify that the file contains computation results.
        Assertions.assertFalse(outputLines.isEmpty(), "Output file is empty: " + outputFile);

        Assertions.assertEquals(1, outputLines.size(),
                "Expected one line of formatted output.");

        String output = outputLines.get(0);
        String[] pairs = output.split(";");

        // Verify that all seven input/result pairs were written.
        Assertions.assertEquals(expectedInputs.size(), pairs.length,
                "Incorrect number of input/result pairs.");

        for (int j = 0; j < pairs.length; j++) {
            String[] parts = pairs[j].split(":", 2);

            Assertions.assertEquals(2, parts.length,
                    "Invalid input/result format: " + pairs[j]);

            int input = Integer.parseInt(parts[0]);
            double computationResult = Double.parseDouble(parts[1]);

            Assertions.assertEquals(expectedInputs.get(j).intValue(), input);

            Assertions.assertTrue(Double.isFinite(computationResult));	
		}
		    System.out.println("Verified output file: " + outputFile.getAbsolutePath());
        	System.out.println("Contents: " + output);

        result.addAll(outputLines);
	}

		return result;
	}

}
