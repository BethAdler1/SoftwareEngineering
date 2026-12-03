package project.api;
import java.util.List;
//wrapper for reading integer data from source 
public interface DataStream {
    List<Integer> getData();

    //indicates if the reading input was successful
    default boolean isSuccessful() {
        return getData() != null;
    }
    //provide information about the read failure, if one occurred
    default String getErrorMessage() {
        return "";
    }
}
