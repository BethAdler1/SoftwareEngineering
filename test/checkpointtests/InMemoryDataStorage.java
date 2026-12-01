package checkpointtests;
import project.api.DataStorageAPI;
import project.api.DataStream;
import project.api.InputSource;
import project.api.OutputDestination;
import project.api.WriteResult;
import project.api.FormattedOutput;

import java.util.List;

public class InMemoryDataStorage implements DataStorageAPI {
    
    @Override
    public DataStream readInputData(InputSource source) {
        if (source instanceof InMemoryInputSource) {
            InMemoryInputSource inMemorySource = (InMemoryInputSource) source;

            return new DataStream() {
                @Override
                public List<Integer> getData() {
                    return inMemorySource.getInputNums();
                }
            };
        }
        return null;
    }

    @Override
    public WriteResult writeOutputData(OutputDestination destination, FormattedOutput data) {
        if (destination instanceof InMemoryOutputDestination) {
            InMemoryOutputDestination inMemoryDestination = (InMemoryOutputDestination) destination;

            inMemoryDestination.getOutputLines().add(data.getContent());
            
            return new WriteResult() {
                @Override
                public boolean isWriteSuccessful() {
                    return true;
                }
            };
        }
        
        return new WriteResult() {
            @Override
            public boolean isWriteSuccessful() {
                return false;
            }
        };
    }
}