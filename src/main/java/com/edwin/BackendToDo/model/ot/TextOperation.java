package com.edwin.BackendToDo.model.ot;

import java.util.ArrayList;
import java.util.List;

public class TextOperation {
    private List<TextOpComponent> ops = new ArrayList<>();
    private String clientId;
    private long baseVersion; // client thinks doc is at this version

    public TextOperation() {}

    public List<TextOpComponent> getOps() { return ops; }
    public void setOps(List<TextOpComponent> ops) { this.ops = ops; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public long getBaseVersion() { return baseVersion; }
    public void setBaseVersion(long baseVersion) { this.baseVersion = baseVersion; }
}


