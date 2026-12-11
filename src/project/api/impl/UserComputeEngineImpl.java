package project.api.impl;
import java.util.List;

import project.api.FormattedOutput;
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
        //Read all input numbers
        DataStream inputData = dataStorageAPI.readInputData(source);

        //Determine delimiters
        char pairDelimiter = (delimiters != null)
               ? delimiters.getPairDelimiter() : ':';

        char resultDelimiter = (delimiters != null)
            ? delimiters.getResultDelimiter() : ',';

        // Build formatted output
        StringBuilder output = new StringBuilder();
       if (inputData == null || inputData.getData() == null || inputData.getData().isEmpty() || !inputData.isSuccessful()) {
            return createJobResult(false);//prevent computationfrom running when reading fails
        } 
        //process each input number independently
        for (Integer inputNum : inputData.getData()) {
            //datastream containing just this input
            DataStream singleInput = new DataStream() {
                @Override
                public List<Integer> getData() {
                    return List.of(inputNum);
                }
            };
            //perform computationon this single input
        ComputationConfig config = null;
        //Pass the input data stream to the computation component
        ComputationResult result = computationAPI.performComputation(singleInput, config);
        //computation will provide computationResult can use get method for both (collection of doubles aka the output of the computation, and the execution metric aka collection of integers aka input value )
       if(result == null || !result.isSuccessful()) {
            return createJobResult(false);//prevent writing when computation fails
       }
       //Format input and corresponding result
       if(output.length() >0) {
        output.append(resultDelimiter);

       }
       output.append(inputNum).append(pairDelimiter).append(result.getResultValue());
    }   
        //packaging fomatted output into an object
        FormattedOutput formattedOutput = new FormattedOutput(output.toString());


        //Request data storage to write the output data to the destination
        WriteResult writeResult = dataStorageAPI.writeOutputData(destination, formattedOutput);
        
        if(writeResult == null){ // if writing fials return unsuccessful config
            System.out.println("writing computation to destination failed");
            return createJobResult(false);//prevent writing when computation fails
        }
        boolean success = writeResult != null && writeResult.isWriteSuccessful();
        return createJobResult(success);
    }
       
private JobConfigResult createJobResult(boolean success) {
        return new JobConfigResult() {
            @Override
            public boolean isSuccessful() {
                return success;
            }
        };
    }

    @Override
    public JobConfigResult configureJobDefault(InputSource source, OutputDestination destination) {
        //delegate default configuration to the main configJob method with null delimiters
        return configureJob(source, destination, null);
    }
}
