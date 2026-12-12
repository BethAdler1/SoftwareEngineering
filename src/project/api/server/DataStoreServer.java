
package project.api.server;

import java.io.IOException;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import project.api.impl.DataStorageImpl;

public class DataStoreServer {

    private static final int PORT = 50052;

    public static void main(String[] args) throws IOException,
            InterruptedException {

        Server server = ServerBuilder
                .forPort(PORT)
                .addService(
                        new DataStoreGrpcService(new DataStorageImpl()))
                .build()
                .start();

        System.out.println(
                "Data Store Server started on port " + PORT);

        server.awaitTermination();
    }
}

