package com.sms.myapp.service.dto;

import java.io.Serializable;

public class OpenAIEmployeeAnalysisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String comment; // Genel analiz ve öneriler
    private String bestEmployee; // Ayın çalışanı
    private String worstEmployee; // En kötü çalışan
    private Double avgResolutionTime; // Ortalama çözüm süresi (gün)
    private String warnings; // Gerekli uyarılar

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getBestEmployee() {
        return bestEmployee;
    }

    public void setBestEmployee(String bestEmployee) {
        this.bestEmployee = bestEmployee;
    }

    public String getWorstEmployee() {
        return worstEmployee;
    }

    public void setWorstEmployee(String worstEmployee) {
        this.worstEmployee = worstEmployee;
    }

    public Double getAvgResolutionTime() {
        return avgResolutionTime;
    }

    public void setAvgResolutionTime(Double avgResolutionTime) {
        this.avgResolutionTime = avgResolutionTime;
    }

    public String getWarnings() {
        return warnings;
    }

    public void setWarnings(String warnings) {
        this.warnings = warnings;
    }

    @Override
    public String toString() {
        return (
            "OpenAIEmployeeAnalysisDTO{" +
            "comment='" +
            comment +
            '\'' +
            ", bestEmployee='" +
            bestEmployee +
            '\'' +
            ", worstEmployee='" +
            worstEmployee +
            '\'' +
            ", avgResolutionTime=" +
            avgResolutionTime +
            ", warnings='" +
            warnings +
            '\'' +
            '}'
        );
    }
}
