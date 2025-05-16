// GraphResponse.java
package com.example.stockport.graph.dto;
import java.util.Map;
public record GraphResponse(Map<String, GraphNode> nodes,
                            Map<String, GraphEdge> edges) {}