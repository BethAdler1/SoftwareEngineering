package project.api.impl;
import java.util.List;
import java.util.Random;

import project.api.ComputationAPI;
import project.api.ComputationConfig;
import project.api.ComputationResult;
import project.api.DataStream;

public class ComputationImpl implements ComputationAPI {
    
    @Override
    public ComputationResult performComputation(DataStream inputData, ComputationConfig config) {
        // Extract N number of trials from the data stream
        try {
            if (inputData == null || inputData.getData() == null || inputData.getData().isEmpty()) {
                throw new IllegalArgumentException("Input data stream is empty or null.");
            }


        List<Integer> data = inputData.getData();

        final int n = (data != null && !data.isEmpty()) ? data.get(0) : 1000000; // Use the first integer from the stream if available, otherwise default to 1,000,000{
          
        // Run the Monte Carlo simulation trials
        long pointsInsideCircle = 0;
        Random random = new Random();

        for (int i = 0; i < n; i++) {
            //generate random coordinates for x, y within the 1 x 1 square [0,1)]
            double x = random.nextDouble();
            double y = random.nextDouble();

            //Check if the point lies inside the quarter-circle of radius 1
            if (x * x + y * y <= 1) {
                pointsInsideCircle++;
            }
        }
        //Estimate Pi using the ratio formula
        double estimatedPi = (n > 0) ? 4.0 * ((double) pointsInsideCircle / n) : 0.0;

        //Return the result object
        return new ComputationResult() {
            @Override
            public double getResultValue() {
                return estimatedPi;
            }

            @Override
            public Integer getInputValue() {
                return n; 
            }
        
        };
    
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Error accessing input data: " + e.getMessage());
        }
    }
}
