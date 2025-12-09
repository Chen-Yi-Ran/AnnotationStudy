package com.example.annotationtest.source.test4;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Create by ChenYiRan on 2025/12/8.
 * Description:
 */

@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.TYPE)
public @interface FruitName {

    String value();
}
