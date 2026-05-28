package com.carbro.admin.domain.model;

import java.util.Map;

public record Analytics(String period, Map<String, Object> data) {}
