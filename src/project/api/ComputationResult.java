package project.api;
//wrapper for computation output/results
public interface ComputationResult {
    //the computed value
    double getResultValue();

    //get the input value 
    Integer getInputValue();

}
