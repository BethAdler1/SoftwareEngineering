package checkpointtests;

import java.util.ArrayList;
import java.util.List;
//import project.api.OutputDestination;

public class InMemoryOutputDestination implements project.api.OutputDestination {
    private final List<String> outputLines = new ArrayList<>();

    public List<String> getOutputLines() {
        return outputLines;
    }
}
