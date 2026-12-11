package project.api.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import project.api.ComputationResult;
import project.api.DataStream;
import project.api.DelimiterOptions;
import project.api.FormattedOutput;
import project.api.InputSource;
import project.api.JobConfigResult;
import project.api.OutputDestination;
import project.api.WriteResult;

// Multithreaded NetworkAPI implementation
public class UserComputeEngineMultiThreadedImpl extends UserComputeEngineImpl {

    // Maximum number of computations that can run concurrently
    private static final int MAX_THREADS = 4;

    public UserComputeEngineMultiThreadedImpl(
            project.api.DataStorageAPI dataStorageAPI,
            project.api.ComputationAPI computationAPI) {

        super(dataStorageAPI, computationAPI);
    }

    @Override
    public JobConfigResult configureJob(
            InputSource source,
            OutputDestination destination,
            DelimiterOptions delimiters) {

        if (source == null || destination == null) {
            return createJobResult(false);
        }

        try {
            // Read input data.
            DataStream inputData = getDataStorageAPI().readInputData(source);

            if (inputData == null
                    || !inputData.isSuccessful()
                    || inputData.getData() == null
                    || inputData.getData().isEmpty()) {
                return createJobResult(false);
            }

            List<Integer> inputNumbers = inputData.getData();

            // Determine delimiters.
            char pairDelimiter = (delimiters != null)
                    ? delimiters.getPairDelimiter() : ':';

            char resultDelimiter = (delimiters != null)
                    ? delimiters.getResultDelimiter() : ',';

            // Create a fixed thread pool.
            ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);

            try {
                // Store futures in the same order as the inputs
                List<Future<ComputationResult>> futures = new ArrayList<>();

                // Submit each computation to the thread pool
                for (Integer inputNum : inputNumbers) {

                    if (inputNum == null) {
                        return createJobResult(false);
                    }

                    DataStream singleInput = new DataStream() {
                        @Override
                        public List<Integer> getData() {
                            return List.of(inputNum);
                        }
                    };

                    futures.add(executor.submit(
                            () -> getComputationAPI().performComputation(singleInput, null)
                    ));
                }

                // Collect results in input order
                StringBuilder output = new StringBuilder();

                for (int i = 0; i < futures.size(); i++) {
                    ComputationResult result = futures.get(i).get();

                    if (result == null || !result.isSuccessful()) {
                        return createJobResult(false);
                    }

                    if (output.length() > 0) {
                        output.append(resultDelimiter);
                    }

                    output.append(inputNumbers.get(i))
                          .append(pairDelimiter)
                          .append(result.getResultValue());
                }

                // Write the formatted results
                FormattedOutput formattedOutput =
                        new FormattedOutput(output.toString());

                WriteResult writeResult = getDataStorageAPI()
                        .writeOutputData(destination, formattedOutput);

                return createJobResult(
                        writeResult != null && writeResult.isWriteSuccessful()
                );

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return createJobResult(false);

            } catch (ExecutionException | RuntimeException e) {
                return createJobResult(false);

            } finally {
                executor.shutdown();
            }

        } catch (RuntimeException e) {
            return createJobResult(false);
        }
    }

    private JobConfigResult createJobResult(boolean success) {
        return new JobConfigResult() {
            @Override
            public boolean isSuccessful() {
                return success;
            }
        };
    }
}
