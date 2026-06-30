package com.backend.ecommerce.mapper;

import com.backend.ecommerce.dto.response.ProductResponse;
import com.backend.ecommerce.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(
            target = "categoryId",
            source = "category.id")

    @Mapping(
            target = "categoryName",
            source = "category.name")

    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(
            List<Product> products);

}