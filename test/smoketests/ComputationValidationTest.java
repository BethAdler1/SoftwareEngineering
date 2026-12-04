package smoketests;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import project.api.ComputationResult;
import project.api.DataStream;
import project.api.impl.ComputationImpl;

class ComputationValidationTest {

    private final ComputationImpl computation = new ComputationImpl();

    @Test
    void testValidPositiveTrialCount() {
        DataStream input = mock(DataStream.class);
        when(input.getData()).thenReturn(List.of(1000));

        ComputationResult result =
                computation.performComputation(input, null);

        assertEquals(1000, result.getInputValue());
        assertTrue(result.getResultValue() >= 0.0);
        assertTrue(result.getResultValue() <= 4.0);
    }

    @Test
    void testNullDataStreamUsesDefaultTrials() {
        ComputationResult result =
                computation.performComputation(null, null);

        assertEquals(1_000_000, result.getInputValue());
        assertTrue(result.getResultValue() >= 0.0);
        assertTrue(result.getResultValue() <= 4.0);
    }

    @Test
    void testEmptyDataUsesDefaultTrials() {
        DataStream input = mock(DataStream.class);
        when(input.getData()).thenReturn(Collections.emptyList());

        ComputationResult result =
                computation.performComputation(input, null);

        assertEquals(1_000_000, result.getInputValue());
    }

    @Test
    void testNullDataListUsesDefaultTrials() {
        DataStream input = mock(DataStream.class);
        when(input.getData()).thenReturn(null);

        ComputationResult result =
                computation.performComputation(input, null);

        assertEquals(1_000_000, result.getInputValue());
    }

  

@Test
void testZeroTrialCountIsRejected() {
    DataStream input = mock(DataStream.class);
    when(input.getData()).thenReturn(List.of(0));

    ComputationResult result =
            computation.performComputation(input, null);

    assertFalse(result.isSuccessful());
    assertEquals(null, result.getInputValue());
}

@Test
void testNegativeTrialCountIsRejected() {
    DataStream input = mock(DataStream.class);
    when(input.getData()).thenReturn(List.of(-10));

    ComputationResult result =
            computation.performComputation(input, null);

    assertFalse(result.isSuccessful());
    assertEquals(null, result.getInputValue());
}
}
