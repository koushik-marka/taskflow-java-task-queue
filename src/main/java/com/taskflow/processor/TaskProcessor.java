package com.taskflow.processor;

import com.taskflow.entity.Task;

public interface TaskProcessor { String process(Task task) throws Exception; }
