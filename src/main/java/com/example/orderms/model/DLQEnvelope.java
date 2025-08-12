package com.example.orderms.model;

import java.util.Map;

public class DLQEnvelope {
    private String originalKey;
    private String originalTopic;
    private int originalPartition;
    private long originalOffset;
    private long timestamp;
    private OrderEvent payload;
    private String error;
    private Map<String, String> headers;

    public String getOriginalKey() { return originalKey; }
    public void setOriginalKey(String originalKey) { this.originalKey = originalKey; }
    public String getOriginalTopic() { return originalTopic; }
    public void setOriginalTopic(String originalTopic) { this.originalTopic = originalTopic; }
    public int getOriginalPartition() { return originalPartition; }
    public void setOriginalPartition(int originalPartition) { this.originalPartition = originalPartition; }
    public long getOriginalOffset() { return originalOffset; }
    public void setOriginalOffset(long originalOffset) { this.originalOffset = originalOffset; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public OrderEvent getPayload() { return payload; }
    public void setPayload(OrderEvent payload) { this.payload = payload; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public Map<String, String> getHeaders() { return headers; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }
}
