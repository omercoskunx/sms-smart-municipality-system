package com.sms.myapp.repository;

import com.sms.myapp.domain.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class CategoryRepositoryWithBagRelationshipsImpl implements CategoryRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String CATEGORIES_PARAMETER = "categories";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Category> fetchBagRelationships(Optional<Category> category) {
        return category.map(this::fetchEmployees);
    }

    @Override
    public Page<Category> fetchBagRelationships(Page<Category> categories) {
        return new PageImpl<>(fetchBagRelationships(categories.getContent()), categories.getPageable(), categories.getTotalElements());
    }

    @Override
    public List<Category> fetchBagRelationships(List<Category> categories) {
        return Optional.of(categories).map(this::fetchEmployees).orElse(Collections.emptyList());
    }

    Category fetchEmployees(Category result) {
        return entityManager
            .createQuery(
                "select distinct category from Category category " +
                "left join fetch category.employees emp " +
                "left join fetch emp.user " +
                "where category.id = :id",
                Category.class
            )
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Category> fetchEmployees(List<Category> categories) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, categories.size()).forEach(index -> order.put(categories.get(index).getId(), index));
        List<Category> result = entityManager
            .createQuery(
                "select distinct category from Category category " +
                "left join fetch category.employees emp " +
                "left join fetch emp.user " +
                "where category in :categories",
                Category.class
            )
            .setParameter(CATEGORIES_PARAMETER, categories)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
