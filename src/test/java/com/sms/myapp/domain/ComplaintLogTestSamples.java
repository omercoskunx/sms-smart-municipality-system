package com.sms.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ComplaintLogTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static ComplaintLog getComplaintLogSample1() {
        return new ComplaintLog()
            .id(1L)
            .oldAssignedEmployee("oldAssignedEmployee1")
            .newAssignedEmployee("newAssignedEmployee1")
            .comment("comment1")
            .changedBy("changedBy1");
    }

    public static ComplaintLog getComplaintLogSample2() {
        return new ComplaintLog()
            .id(2L)
            .oldAssignedEmployee("oldAssignedEmployee2")
            .newAssignedEmployee("newAssignedEmployee2")
            .comment("comment2")
            .changedBy("changedBy2");
    }

    public static ComplaintLog getComplaintLogRandomSampleGenerator() {
        return new ComplaintLog()
            .id(longCount.incrementAndGet())
            .oldAssignedEmployee(UUID.randomUUID().toString())
            .newAssignedEmployee(UUID.randomUUID().toString())
            .comment(UUID.randomUUID().toString())
            .changedBy(UUID.randomUUID().toString());
    }
}
