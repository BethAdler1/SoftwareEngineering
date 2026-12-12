
package project.api.server;

import java.nio.file.Path;

import io.grpc.stub.StreamObserver;

import project.api.DelimiterOptions;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.InMemoryInputSource;
import project.api.JobConfigResult;
import project.api.UserComputeEngineAPI;

import project.api.grpc.ComputeEngineServiceGrpc;
import project.api.grpc.ComputeJobRequest;
import project.api.grpc.ComputeJobResponse;

public class ComputeEngineGrpcService
        extends ComputeEngineServiceGrpc.ComputeEngineServiceImplBase {

    private final UserComputeEngineAPI computeEngine;

    public ComputeEngineGrpcService(UserComputeEngineAPI computeEngine) {
        this.computeEngine = computeEngine;
    }

    @Override
    public void submitJob(
            ComputeJobRequest request,
            StreamObserver<ComputeJobResponse> responseObserver) {

        ComputeJobResponse.Builder response =
                ComputeJobResponse.newBuilder();

        try {
            if (request.getOutputFilePath().isBlank()) {
                throw new IllegalArgumentException(
                        "Output file path cannot be empty.");
            }

            FileOutputDestination destination =
                    new FileOutputDestination(
                            Path.of(request.getOutputFilePath()));

            JobConfigResult result;

            if (request.getUseFileInput()) {

                if (request.getInputFilePath().isBlank()) {
                    throw new IllegalArgumentException(
                            "Input file path cannot be empty.");
                }

                FileInputSource source =
                        new FileInputSource(
                                Path.of(request.getInputFilePath()));

                result = configureJob(source, destination, request);

            } else {

                InMemoryInputSource source =
                        new InMemoryInputSource(request.getInputNumbersList());

                result = configureJob(source, destination, request);
            }

            boolean successful = result != null && result.isSuccessful();

            response.setSuccessful(successful);

            response.setMessage(successful
                    ? "Job completed successfully. Output written to: "
                            + request.getOutputFilePath()
                    : "Job failed. Check the input and output paths.");

        } catch (RuntimeException e) {

            response.setSuccessful(false);

            response.setMessage(e.getMessage() == null
                    ? "An error occurred while processing the job."
                    : e.getMessage());
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    private JobConfigResult configureJob(
            project.api.InputSource source,
            FileOutputDestination destination,
            ComputeJobRequest request) {

        String pair = request.getPairDelimiter();
        String result = request.getResultDelimiter();

        if (pair.isBlank() && result.isBlank()) {
            return computeEngine.configureJobDefault(source, destination);
        }

        char pairDelimiter = pair.isBlank() ? ':' : getDelimiter(pair);
        char resultDelimiter = result.isBlank() ? ',' : getDelimiter(result);

        DelimiterOptions delimiters =
                new DelimiterOptions(pairDelimiter, resultDelimiter, false);

        return computeEngine.configureJob(source, destination, delimiters);
    }

    private char getDelimiter(String delimiter) {
        if (delimiter.length() != 1) {
            throw new IllegalArgumentException(
                    "Each delimiter must be exactly one character.");
        }

        return delimiter.charAt(0);
    }
}

