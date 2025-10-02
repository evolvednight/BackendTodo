package com.edwin.BackendToDo.model.ot;

public class ApplyTextOperationRequest {
    private int taskId;
    private TextOperation operation;

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public TextOperation getOperation() { return operation; }
    public void setOperation(TextOperation operation) { this.operation = operation; }
}


