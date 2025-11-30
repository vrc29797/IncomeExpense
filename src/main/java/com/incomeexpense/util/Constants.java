package com.incomeexpense.util;

import java.math.BigDecimal;

public final class Constants {

    private Constants() {
        // Utility class - prevent instantiation
    }

    // Default values
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int DEFAULT_TOP_CATEGORIES_LIMIT = 5;
    public static final int MIN_TOP_CATEGORIES_LIMIT = 1;
    
    // Percentage calculation
    public static final int PERCENTAGE_MULTIPLIER = 100;
    public static final int PERCENTAGE_SCALE = 4;
    
    // Amount validation
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    
    // Tag prefix
    public static final String TAG_PREFIX = "#";
    public static final String EMPTY_STRING = "";
    
    // Array indices for query results
    public static final int DATE_INDEX = 0;
    public static final int INCOME_INDEX = 1;
    public static final int EXPENSE_INDEX = 2;
    public static final int CATEGORY_NAME_INDEX = 0;
    public static final int CATEGORY_AMOUNT_INDEX = 1;
}

