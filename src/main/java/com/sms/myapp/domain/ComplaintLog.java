package com.sms.myapp.domain;

import com.sms.myapp.domain.enumeration.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ComplaintLog.
 */
@Entity
@Table(name = "complaint_log")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ComplaintLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", nullable = false)
    private Status oldStatus;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private Status newStatus;

    @Column(name = "old_assigned_employee")
    private String oldAssignedEmployee;

    @Column(name = "new_assigned_employee")
    private String newAssignedEmployee;

    @Column(name = "comment")
    private String comment;

    @Column(name = "change_date")
    private Instant changeDate;

    @NotNull
    @Column(name = "changed_by", nullable = false)
    private String changedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ComplaintLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Status getOldStatus() {
        return this.oldStatus;
    }

    public ComplaintLog oldStatus(Status oldStatus) {
        this.setOldStatus(oldStatus);
        return this;
    }

    public void setOldStatus(Status oldStatus) {
        this.oldStatus = oldStatus;
    }

    public Status getNewStatus() {
        return this.newStatus;
    }

    public ComplaintLog newStatus(Status newStatus) {
        this.setNewStatus(newStatus);
        return this;
    }

    public void setNewStatus(Status newStatus) {
        this.newStatus = newStatus;
    }

    public String getOldAssignedEmployee() {
        return this.oldAssignedEmployee;
    }

    public ComplaintLog oldAssignedEmployee(String oldAssignedEmployee) {
        this.setOldAssignedEmployee(oldAssignedEmployee);
        return this;
    }

    public void setOldAssignedEmployee(String oldAssignedEmployee) {
        this.oldAssignedEmployee = oldAssignedEmployee;
    }

    public String getNewAssignedEmployee() {
        return this.newAssignedEmployee;
    }

    public ComplaintLog newAssignedEmployee(String newAssignedEmployee) {
        this.setNewAssignedEmployee(newAssignedEmployee);
        return this;
    }

    public void setNewAssignedEmployee(String newAssignedEmployee) {
        this.newAssignedEmployee = newAssignedEmployee;
    }

    public String getComment() {
        return this.comment;
    }

    public ComplaintLog comment(String comment) {
        this.setComment(comment);
        return this;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Instant getChangeDate() {
        return this.changeDate;
    }

    public ComplaintLog changeDate(Instant changeDate) {
        this.setChangeDate(changeDate);
        return this;
    }

    public void setChangeDate(Instant changeDate) {
        this.changeDate = changeDate;
    }

    public String getChangedBy() {
        return this.changedBy;
    }

    public ComplaintLog changedBy(String changedBy) {
        this.setChangedBy(changedBy);
        return this;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComplaintLog)) {
            return false;
        }
        return getId() != null && getId().equals(((ComplaintLog) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ComplaintLog{" +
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
