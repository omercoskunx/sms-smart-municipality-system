package com.sms.myapp.service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sms.myapp.domain.enumeration.Status;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.sms.myapp.domain.ComplaintLog} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ComplaintLogDTO implements Serializable {

    private Long id;

    @NotNull
    private Status oldStatus;

    @NotNull
    private Status newStatus;

    private String oldAssignedEmployee;

    private String newAssignedEmployee;

    private String comment;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Instant changeDate;

    @NotNull
    private String changedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Status getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(Status oldStatus) {
        this.oldStatus = oldStatus;
    }

    public Status getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(Status newStatus) {
        this.newStatus = newStatus;
    }

    public String getOldAssignedEmployee() {
        return oldAssignedEmployee;
    }

    public void setOldAssignedEmployee(String oldAssignedEmployee) {
        this.oldAssignedEmployee = oldAssignedEmployee;
    }

    public String getNewAssignedEmployee() {
        return newAssignedEmployee;
    }

    public void setNewAssignedEmployee(String newAssignedEmployee) {
        this.newAssignedEmployee = newAssignedEmployee;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Instant getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(Instant changeDate) {
        this.changeDate = changeDate;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComplaintLogDTO)) {
            return false;
        }

        ComplaintLogDTO complaintLogDTO = (ComplaintLogDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, complaintLogDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ComplaintLogDTO{" +
            "id=" + getId() +
            ", oldStatus='" + getOldStatus() + "'" +
            ", newStatus='" + getNewStatus() + "'" +
            ", oldAssignedEmployee='" + getOldAssignedEmployee() + "'" +
            ", newAssignedEmployee='" + getNewAssignedEmployee() + "'" +
            ", comment='" + getComment() + "'" +
            ", changeDate='" + getChangeDate() + "'" +
            ", changedBy='" + getChangedBy() + "'" +
            "}";
    }
}
