package com.bookstore.repository.projection;

import java.math.BigDecimal;

public interface TopSellingBookProjection {

    Long getBookId();

    String getBookTitle();

    Long getUnitsSold();

    BigDecimal getRevenue();
}