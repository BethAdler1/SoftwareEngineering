
package project.api.server;

import java.io.IOException;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import project.api.impl.ComputationImpl;
import project.api.impl.DataStorageGrpcClient;
import project.api.impl.UserComputeEngineMultiThreadedImpl;

public class ComputeEngineServer {

    private static final int PORT = 50051;

    public static void main(String[] args)
            throws IOException, InterruptedException {

        DataStorageGrpcClient dataStorageClient =
                new DataStorageGrpcClient("localhost", 50052);

        UserComputeEngineMultiThreadedImpl computeEngine =
                new UserComputeEngineMultiThreadedImpl(
                        dataStorageClient,
                        new ComputationImpl());

        Server server = ServerBuilder.forPort(PORT)
                .addService(new ComputeEngineGrpcService(computeEngine))
                .build()
                .start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down compute engine server.");
            server.shutdown();
            dataStorageClient.close();
        }));

        System.out.println(
                "Compute Engine Server started on port " + PORT);

        server.awaitTermination();
    }
}

