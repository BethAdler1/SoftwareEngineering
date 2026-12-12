package project.api;

import java.util.List;
import java.util.Objects;

public class InMemoryInputSource implements InputSource {

    private final List<Integer> numbers;

    public InMemoryInputSource(List<Integer> numbers) {
        this.numbers = List.copyOf(Objects.requireNonNull(numbers));
    }

    public List<Integer> getNumbers() {
        return numbers;
    }
}
