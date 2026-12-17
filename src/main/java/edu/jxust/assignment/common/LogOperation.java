package edu.jxust.assignment.common;
import java.lang.annotation.*;
@Target(ElementType.METHOD) @Retention(RetentionPolicy.RUNTIME) @Documented
public @interface LogOperation { String value(); }
