package project.api.impl;
import java.util.List;
import java.util.Random;

import project.api.ComputationAPI;
import project.api.ComputationConfig;
import project.api.ComputationResult;
import project.api.DataStream;

public class ComputationImpl implements ComputationAPI {
    
    private static final int DEFAULT_TRIALS = 1_000_000;

    @Override
    public ComputationResult performComputation(DataStream inputData, ComputationConfig config) {
        
        try {
            //ComputationConfig is currently unused placeholder, the computation does not use it so ComputationConfig does not need to be validated
        // Extract N number of trials from the data stream
            final int n = retrieveTrialCount(inputData);       
          
        // Run the Monte Carlo simulation trials
        long pointsInsideCircle = 0;
        Random random = new Random(12345L);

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
        final double estimatedPi = (n > 0) ? 4.0 * ((double) pointsInsideCircle / n) : 0.0;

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

            @Override
            public boolean isSuccessful() {
                return true; // Computation is successful if it completes without errors
            }
        };

    } catch (IllegalArgumentException e){
        //invalid trail counts 
        return createFailedResult();

    } catch (RuntimeException e) {
        return createFailedResult();
    }
}
    private int retrieveTrialCount(DataStream inputData) {
        if (inputData == null ){
            return DEFAULT_TRIALS; // Use default if no data is provided
        }
        List<Integer> data = inputData.getData();
        if (data == null || data.isEmpty()) {
            return DEFAULT_TRIALS; // Use default if no data is provided
        }
        Integer first = data.get(0);
        if (first == null || first <= 0) {
            throw new IllegalArgumentException("Trial count must be a positive integer.");
        }
        return first;
    }
    private ComputationResult createFailedResult() {
                    // Return a failed ComputationResult if the input is invalid
            return new ComputationResult() {
                @Override
                public double getResultValue() {
                    return 0.0;
                }

                @Override
                public Integer getInputValue() {
                    return null; // Indicate that the input was invalid
                }

                @Override
                public boolean isSuccessful() {
                    return false; // Indicate failure
                }
            };
    }
    
}
