
package project.api.impl;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import project.api.DataStorageAPI;
import project.api.DataStream;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.FormattedOutput;
import project.api.InMemoryInputSource;
import project.api.InputSource;
import project.api.OutputDestination;
import project.api.WriteResult;

import project.api.grpc.DataStoreServiceGrpc;
import project.api.grpc.ReadInputRequest;
import project.api.grpc.ReadInputResponse;
import project.api.grpc.WriteOutputRequest;
import project.api.grpc.WriteOutputResponse;

public class DataStorageGrpcClient implements DataStorageAPI, AutoCloseable {

    private final ManagedChannel channel;
    private final DataStoreServiceGrpc.DataStoreServiceBlockingStub blockingStub;

    public DataStorageGrpcClient() {
        this("localhost", 50052);
    }

    public DataStorageGrpcClient(String host, int port) {
        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        blockingStub = DataStoreServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public DataStream readInputData(InputSource source) {

        ReadInputRequest.Builder request = ReadInputRequest.newBuilder();

        if (source instanceof FileInputSource) {
            Path path = ((FileInputSource) source).getFilePath();

            request.setUseFileInput(true);
            request.setInputFilePath(path.toString());

        } else if (source instanceof InMemoryInputSource) {

            request.setUseFileInput(false);
            request.addAllInputNumbers(
                    ((InMemoryInputSource) source).getNumbers());

        } else {
            return failedDataStream("Unsupported input source.");
        }

        try {
            ReadInputResponse response = blockingStub.readInput(request.build());

            if (!response.getSuccessful()) {
                return failedDataStream(response.getErrorMessage());
            }

            List<Integer> numbers = List.copyOf(response.getNumbersList());

            return new DataStream() {
                @Override
                public List<Integer> getData() {
                    return numbers;
                }
            };

        } catch (RuntimeException e) {
            return failedDataStream(
                    "Data store communication failed: " + e.getMessage());
        }
    }

    @Override
    public WriteResult writeOutputData(
            OutputDestination destination,
            FormattedOutput data) {

        if (!(destination instanceof FileOutputDestination) || data == null) {
            return createWriteResult(false);
        }

        try {
            Path path = ((FileOutputDestination) destination).getFilePath();

            WriteOutputRequest request = WriteOutputRequest.newBuilder()
                    .setOutputFilePath(path.toString())
                    .setContent(data.getContent())
                    .build();

            WriteOutputResponse response =
                    blockingStub.writeOutput(request);

            return createWriteResult(response.getSuccessful());

        } catch (RuntimeException e) {
            return createWriteResult(false);
        }
    }

    private DataStream failedDataStream(String errorMessage) {
        return new DataStream() {
            @Override
            public List<Integer> getData() {
                return Collections.emptyList();
            }

            @Override
            public boolean isSuccessful() {
                return false;
            }

            @Override
            public String getErrorMessage() {
                return errorMessage;
            }
        };
    }

    private WriteResult createWriteResult(boolean successful) {
        return new WriteResult() {
            @Override
            public boolean isWriteSuccessful() {
                return successful;
            }
        };
    }

    @Override
    public void close() {
        channel.shutdown();
    }
}

