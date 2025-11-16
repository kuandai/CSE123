package io.cse123hw;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.*;

import io.cse123hw.Classifier;

public class ClassifierTest {

    @Test
    @DisplayName("Classifier Create from Empty")
    public void classifierCreateFromEmpty() {
        assertThrows(IllegalArgumentException.class, ()->{
            Classifier c = new Classifier(new ArrayList<TextBlock>(), new ArrayList<String>());
        });
    }
}
