package com.grading.config;

import com.grading.services.GpaService;
import com.grading.services.interfaces.IGpaService;

public class ServiceConfig {

    public static final IGpaService gpa = new GpaService();
}
