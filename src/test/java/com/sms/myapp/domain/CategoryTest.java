package com.sms.myapp.domain;

import static com.sms.myapp.domain.CategoryTestSamples.*;
import static com.sms.myapp.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CategoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Category.class);
        Category category1 = getCategorySample1();
        Category category2 = new Category();
        assertThat(category1).isNotEqualTo(category2);

        category2.setId(category1.getId());
        assertThat(category1).isEqualTo(category2);

        category2 = getCategorySample2();
        assertThat(category1).isNotEqualTo(category2);
    }

    @Test
    void employeesTest() {
        Category category = getCategoryRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        category.addEmployees(employeeBack);
        assertThat(category.getEmployees()).containsOnly(employeeBack);

        category.removeEmployees(employeeBack);
        assertThat(category.getEmployees()).doesNotContain(employeeBack);

        category.employees(new HashSet<>(Set.of(employeeBack)));
        assertThat(category.getEmployees()).containsOnly(employeeBack);

        category.setEmployees(new HashSet<>());
        assertThat(category.getEmployees()).doesNotContain(employeeBack);
    }
}
