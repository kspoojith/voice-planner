package com.tripfactory.voice_planner.rules;

import java.util.List;
import java.util.Map;

public interface PackingRule {
    boolean matches(Map<String, Object> context);
    
    // OLD: List<String> getItems();
    // NEW: Returns smart items with reasons
    List<PackingItem> getItems(Map<String, Object> context);
    
    String getCategory();
}