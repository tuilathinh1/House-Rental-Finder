package com.university.houserental.controller;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchStatsTemplateTest {
    private String render(Page<?> page) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        Context context = new Context();
        context.setVariable("page", page);
        context.setVariable("itemName", "tin");
        return engine.process("fragments/search-stats", context);
    }

    @Test
    void showsFirstAndPartialLastPage() {
        String first = render(new PageImpl<>(Collections.nCopies(10, "x"), PageRequest.of(0, 10), 23));
        String last = render(new PageImpl<>(List.of("x", "y", "z"), PageRequest.of(2, 10), 23));
        assertTrue(first.contains("Đang hiển thị 1–10 trong 23 tin"));
        assertTrue(last.contains("Đang hiển thị 21–23 trong 23 tin"));
    }

    @Test
    void doesNotDisplayAnInvalidRangeForAnEmptyPage() {
        assertFalse(render(Page.empty()).contains("Đang hiển thị"));
        assertFalse(render(new PageImpl<>(List.of(), PageRequest.of(9, 10), 23)).contains("Đang hiển thị"));
    }
}

