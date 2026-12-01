package project.api.impl;

import java.util.Collections;
import java.util.List;

import project.api.ComputationAPI;
import project.api.ComputationConfig;
import project.api.ComputationResult;
import project.api.DataStorageAPI;
import project.api.DataStream;
import project.api.DelimiterOptions;
import project.api.InputSource;
import project.api.JobConfigResult;
import project.api.OutputDestination;
import project.api.UserComputeEngineAPI;
import project.api.WriteResult;
//network API implementation
public class UserComputeEngineImpl implements UserComputeEngineAPI {

    private final DataStorageAPI dataStorageAPI;
    private final ComputationAPI computationAPI;
    
    //explicit constructor wiring the dependencies
    public UserComputeEngineImpl(DataStorageAPI dataStorageAPI, ComputationAPI computationAPI) {
        this.dataStorageAPI = dataStorageAPI;
        this.computationAPI = computationAPI;
    }

    @Override
    public JobConfigResult configureJob(InputSource source, OutputDestination destination, DelimiterOptions delimiters) {
        
        //Request processAPI (dataStorageAPI) to read input data from the source
        DataStream inputData = dataStorageAPI.readInputData(source);

        //Pass the input data stream to the computation component
        //passing default config for now want to get rid of the config object and just pass the input data stream to the computation compent
        ComputationConfig config = null;
        ComputationResult computationResult = computationAPI.performComputation(inputData, config);
        //computation will provide computationResult can use get method for both (collection of doubles aka the output of the computation, and the execution metric aka collection of integers aka input value )
              
        //map input data <"Integer delimiterOption(:) Double"> to ouput, into a collection of strings that can bez
       
        //collection of strings to be written to the output destination
        List<String> outputData = Collections.emptyList();
        //each input number has a corresponding output result, so we can iterate over the input data and map it to the output result
        outputData = new ArrayList<>();
        for (int i = 0; i < inputData.getData().size(); i ++) {
            double result = computationResult.getResultValue();
            long inputNum = computationResult.getExecutionMetric();
            outputData.add(inputNum + (delimiters != null ? delimiters.getDelimiter() : ':') + result ).toString();
        }

        //Request data storage to write the output data to the destination
        WriteResult writeResult = dataStorageAPI.writeOutputData(destination, outputData);
        final boolean writeSucceeded = (writeResult != null) ? writeResult.isWriteSuccessful() : true;
        final boolean jobSucceeded = (computationResult != null) && writeSucceeded;
        //Return a job configuration result status back to the user
        return new JobConfigResult() {
            //add methods required by jobConfigResult interface
            @Override
            public boolean isSuccessful() {
                return jobSucceeded;
            }
        };
    }
    @Override
    public JobConfigResult configureJobDefault(InputSource source, OutputDestination destination) {
        //delegate default configuration to the main configJob method with null delimiters
        return configureJob(source, destination, null);
    }
}
