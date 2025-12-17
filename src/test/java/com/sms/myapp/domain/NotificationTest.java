package com.sms.myapp.domain;

import static com.sms.myapp.domain.ComplaintTestSamples.*;
import static com.sms.myapp.domain.NotificationTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notification.class);
        Notification notification1 = getNotificationSample1();
        Notification notification2 = new Notification();
        assertThat(notification1).isNotEqualTo(notification2);

        notification2.setId(notification1.getId());
        assertThat(notification1).isEqualTo(notification2);

        notification2 = getNotificationSample2();
        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void complaintTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        Complaint complaintBack = getComplaintRandomSampleGenerator();

        notification.setComplaint(complaintBack);
        assertThat(notification.getComplaint()).isEqualTo(complaintBack);

        notification.complaint(null);
        assertThat(notification.getComplaint()).isNull();
    }
}
