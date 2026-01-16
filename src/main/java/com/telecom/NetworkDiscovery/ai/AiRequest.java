package com.telecom.NetworkDiscovery.ai;

import com.telecom.NetworkDiscovery.enums.UserRole;

public class AiRequest {
    
    private String query;
    private UserRole context; // Changed from String to Enum

    // Getters and Setters
    public String getQuery() { 
        return query; 
    }

    public void setQuery(String query) { 
        this.query = query; 
    }
    
    public UserRole getContext() { 
        return context; 
    }

    public void setContext(UserRole context) { 
        this.context = context; 
    }
}