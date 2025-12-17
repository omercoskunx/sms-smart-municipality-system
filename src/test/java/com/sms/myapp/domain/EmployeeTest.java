package com.sms.myapp.domain;

import static com.sms.myapp.domain.CategoryTestSamples.*;
import static com.sms.myapp.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Employee.class);
        Employee employee1 = getEmployeeSample1();
        Employee employee2 = new Employee();
        assertThat(employee1).isNotEqualTo(employee2);

        employee2.setId(employee1.getId());
        assertThat(employee1).isEqualTo(employee2);

        employee2 = getEmployeeSample2();
        assertThat(employee1).isNotEqualTo(employee2);
    }

    @Test
    void categoriesTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Category categoryBack = getCategoryRandomSampleGenerator();

        employee.addCategories(categoryBack);
        assertThat(employee.getCategories()).containsOnly(categoryBack);
        assertThat(categoryBack.getEmployees()).containsOnly(employee);

        employee.removeCategories(categoryBack);
        assertThat(employee.getCategories()).doesNotContain(categoryBack);
        assertThat(categoryBack.getEmployees()).doesNotContain(employee);

        employee.categories(new HashSet<>(Set.of(categoryBack)));
        assertThat(employee.getCategories()).containsOnly(categoryBack);
        assertThat(categoryBack.getEmployees()).containsOnly(employee);

        employee.setCategories(new HashSet<>());
        assertThat(employee.getCategories()).doesNotContain(categoryBack);
        assertThat(categoryBack.getEmployees()).doesNotContain(employee);
    }
}
