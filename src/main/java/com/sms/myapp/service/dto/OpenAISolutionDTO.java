package com.sms.myapp.service.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Yapay zeka tarafından sunulan çözüm önerileri için DTO.
 */
public class OpenAISolutionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String summary;
    private List<String> suggestedActions = new ArrayList<>();
    private List<String> additionalResources = new ArrayList<>();
    private String estimatedTimeToResolve;
    private String customerResponseSuggestion;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getSuggestedActions() {
        return suggestedActions;
    }

    public void setSuggestedActions(List<String> suggestedActions) {
        this.suggestedActions = suggestedActions;
    }

    public List<String> getAdditionalResources() {
        return additionalResources;
    }

    public void setAdditionalResources(List<String> additionalResources) {
        this.additionalResources = additionalResources;
    }

    public String getEstimatedTimeToResolve() {
        return estimatedTimeToResolve;
    }

    public void setEstimatedTimeToResolve(String estimatedTimeToResolve) {
        this.estimatedTimeToResolve = estimatedTimeToResolve;
    }

    public String getCustomerResponseSuggestion() {
        return customerResponseSuggestion;
    }

    public void setCustomerResponseSuggestion(String customerResponseSuggestion) {
        this.customerResponseSuggestion = customerResponseSuggestion;
    }

    @Override
    public String toString() {
        return (
            "OpenAISolutionDTO{" +
            "summary='" +
            summary +
            '\'' +
            ", suggestedActions=" +
            suggestedActions +
            ", additionalResources=" +
            additionalResources +
            ", estimatedTimeToResolve='" +
            estimatedTimeToResolve +
            '\'' +
            ", customerResponseSuggestion='" +
            customerResponseSuggestion +
            '\'' +
            '}'
        );
    }
}
