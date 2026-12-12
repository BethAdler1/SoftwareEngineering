
package project.api.server;

import java.nio.file.Path;

import io.grpc.stub.StreamObserver;

import project.api.DataStorageAPI;
import project.api.DataStream;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.FormattedOutput;
import project.api.InMemoryInputSource;
import project.api.WriteResult;

import project.api.grpc.DataStoreServiceGrpc;
import project.api.grpc.ReadInputRequest;
import project.api.grpc.ReadInputResponse;
import project.api.grpc.WriteOutputRequest;
import project.api.grpc.WriteOutputResponse;

public class DataStoreGrpcService
        extends DataStoreServiceGrpc.DataStoreServiceImplBase {

    private final DataStorageAPI dataStorageAPI;

    public DataStoreGrpcService(DataStorageAPI dataStorageAPI) {
        this.dataStorageAPI = dataStorageAPI;
    }

    @Override
    public void readInput(
            ReadInputRequest request,
            StreamObserver<ReadInputResponse> responseObserver) {

        ReadInputResponse.Builder response =
                ReadInputResponse.newBuilder();

        try {
            // Convert the gRPC request into an existing InputSource.
            project.api.InputSource source;

            if (request.getUseFileInput()) {
                source = new FileInputSource(
                        Path.of(request.getInputFilePath()));
            } else {
                source = new InMemoryInputSource(
                        request.getInputNumbersList());
            }

            DataStream dataStream =
                    dataStorageAPI.readInputData(source);

            if (dataStream == null || !dataStream.isSuccessful()) {
                response.setSuccessful(false);

                response.setErrorMessage(
                        dataStream == null
                                ? "Data store returned no response."
                                : dataStream.getErrorMessage());

            } else {
                response.setSuccessful(true);
                response.addAllNumbers(dataStream.getData());
            }

        } catch (RuntimeException e) {
            response.setSuccessful(false);
            response.setErrorMessage(e.getMessage() == null
                    ? "Unable to read input data."
                    : e.getMessage());
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    @Override
    public void writeOutput(
            WriteOutputRequest request,
            StreamObserver<WriteOutputResponse> responseObserver) {

        WriteOutputResponse.Builder response =
                WriteOutputResponse.newBuilder();

        try {
            if (request.getOutputFilePath().isBlank()) {
                throw new IllegalArgumentException(
                        "Output file path is empty.");
            }

            FileOutputDestination destination =
                    new FileOutputDestination(
                            Path.of(request.getOutputFilePath()));

            FormattedOutput output =
                    new FormattedOutput(request.getContent());

            WriteResult result =
                    dataStorageAPI.writeOutputData(destination, output);

            boolean successful =
                    result != null && result.isWriteSuccessful();

            response.setSuccessful(successful);

            if (!successful) {
                response.setErrorMessage("Unable to write output file.");
            }

        } catch (RuntimeException e) {
            response.setSuccessful(false);
            response.setErrorMessage(e.getMessage() == null
                    ? "Unable to write output file."
                    : e.getMessage());
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}

