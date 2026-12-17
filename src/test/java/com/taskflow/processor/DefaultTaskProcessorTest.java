package com.taskflow.processor;

import com.taskflow.entity.*;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DefaultTaskProcessorTest {
    private final DefaultTaskProcessor processor=new DefaultTaskProcessor();
    @Test void printsMessage() throws Exception { assertEquals("hello",processor.process(new Task(UUID.randomUUID(),TaskType.PRINT_MESSAGE,"hello",null,null,null))); }
    @Test void addsNumbers() throws Exception { assertEquals("7",processor.process(new Task(UUID.randomUUID(),TaskType.ADD,null,3L,4L,null))); }
    @Test void rejectsOverflowingAddition() { assertThrows(ArithmeticException.class,()->processor.process(new Task(UUID.randomUUID(),TaskType.ADD,null,Long.MAX_VALUE,1L,null))); }
}
