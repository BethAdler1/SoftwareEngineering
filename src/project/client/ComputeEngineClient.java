
package project.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import project.api.grpc.ComputeEngineServiceGrpc;
import project.api.grpc.ComputeJobRequest;
import project.api.grpc.ComputeJobResponse;

public class ComputeEngineClient {

    public static void main(String[] args) {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 50051)
                .usePlaintext()
                .build();

        try (Scanner scanner = new Scanner(System.in)) {

            ComputeEngineServiceGrpc.ComputeEngineServiceBlockingStub stub =
                    ComputeEngineServiceGrpc.newBlockingStub(channel);

            ComputeJobRequest.Builder request =
                    ComputeJobRequest.newBuilder();

            System.out.println("=== Compute Engine Client ===");
            System.out.println("Choose your input type:");
            System.out.println("1. Input file");
            System.out.println("2. Type in numbers");

            System.out.print("Enter choice (1 or 2): ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {

                request.setUseFileInput(true);

                System.out.print("Enter input file path: ");
                request.setInputFilePath(scanner.nextLine().trim());

            } else if (choice.equals("2")) {

                request.setUseFileInput(false);

                System.out.print(
                        "Enter numbers separated by commas or spaces: ");

                String input = scanner.nextLine().trim();

                List<Integer> numbers = new ArrayList<>();

                try {
                    for (String token : input.split("[,\\s]+")) {
                        if (!token.isBlank()) {
                            numbers.add(Integer.parseInt(token));
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println(
                            "Invalid input. Please enter whole numbers.");
                    return;
                }

                if (numbers.isEmpty()) {
                    System.out.println("You must enter at least one number.");
                    return;
                }

                request.addAllInputNumbers(numbers);

            } else {
                System.out.println("Invalid choice.");
                return;
            }

            System.out.print("Enter output file path: ");
            String outputPath = scanner.nextLine().trim();

            if (outputPath.isBlank()) {
                System.out.println("Output file path cannot be empty.");
                return;
            }

            request.setOutputFilePath(outputPath);

            System.out.println();
            System.out.println(
                    "Optional output delimiters (press Enter for defaults).");
            System.out.println("Default pair delimiter: :");
            System.out.println("Default result delimiter: ,");

            System.out.print(
                    "Enter pair delimiter (between input and result): ");
            String pairDelimiter = scanner.nextLine();

            System.out.print(
                    "Enter result delimiter (between result pairs): ");
            String resultDelimiter = scanner.nextLine();

            request.setPairDelimiter(pairDelimiter);
            request.setResultDelimiter(resultDelimiter);

            System.out.println();
            System.out.println("Submitting computation...");

            try {
                ComputeJobResponse response =
                        stub.submitJob(request.build());

                if (response.getSuccessful()) {
                    System.out.println("SUCCESS: " + response.getMessage());
                } else {
                    System.out.println("FAILURE: " + response.getMessage());
                }

            } catch (StatusRuntimeException e) {
                System.out.println(
                        "Could not communicate with the compute server: "
                                + e.getStatus());
            }

        } finally {
            channel.shutdown();
        }
    }
}
