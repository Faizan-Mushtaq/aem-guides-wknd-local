package com.adobe.aem.guides.wknd.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.InjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.*;

@Model(adaptables = Resource.class)
public class ProductShowcaseModel {

    @ChildResource(injectionStrategy = InjectionStrategy.OPTIONAL)
    private List<Resource> categories;

    @ValueMapValue(name = "displayMode", injectionStrategy = InjectionStrategy.OPTIONAL)
    private String displayMode;
    private List<Map<String, Object>> categoryProductList;

    @PostConstruct
    protected void init() {
        if (Objects.nonNull(categories)) {
            categoryProductList = getProductAndCategories();
        }
    }

    public List<Map<String, Object>> getProductAndCategories() {
        List<Map<String, Object>> items = new ArrayList<>();
        if (categories != null) {
            for (Resource categoryResource : categories) {
                Map<String, Object> categoryMap = new HashMap<>();
                ValueMap l1 = categoryResource.getValueMap();
                // Level 1 properties
                categoryMap.put("categoryTitle", l1.get("categoryTitle", ""));
                categoryMap.put("category", l1.get("category", ""));
                categoryMap.put("categoryImageRef", l1.get("categoryImageRef", ""));

                // Level 2: nested products multifield
                Resource productsResource = categoryResource.getChild("products");
                List<Map<String, Object>> products = getProducts(productsResource);

                categoryMap.put("products", products);
                items.add(categoryMap);
            }
        }
        return items;
    }

    public List<Map<String, Object>> getProducts(Resource productsResource) {
        List<Map<String, Object>> products = new ArrayList<>();

        if (productsResource != null) {
            for (Resource productResource : productsResource.getChildren()) {
                Map<String, Object> productMap = new HashMap<>();
                ValueMap l2 = productResource.getValueMap();
                productMap.put("productname", l2.get("productname", ""));
                productMap.put("stock", l2.get("stock", ""));
                productMap.put("price", l2.get("price", ""));
                productMap.put("productImageRef", l2.get("productImageRef", ""));
                products.add(productMap);
            }
        }
        return products;
    }

    public List<Resource> getCategories() {
        return categories;
    }

    public List<Map<String, Object>> getCategoryProductList() {
        return categoryProductList;
    }

    public String getDisplayMode() {
        return (displayMode == null || displayMode.isEmpty()) ? "grid" : displayMode;
    }
}
