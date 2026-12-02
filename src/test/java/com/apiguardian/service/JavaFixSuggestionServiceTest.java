package com.apiguardian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class JavaFixSuggestionServiceTest {

    @Test
    void testGenerateFixSuggestion() {

        OllamaService ollamaService = mock(OllamaService.class);

        when(ollamaService.generateResponse(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("return a + b;");

        JavaFixSuggestionService service =
                new JavaFixSuggestionService(ollamaService);

        String result = service.generateFixSuggestion(
                "MODIFIED",
                "return a - b;",
                "return a + b;"
        );

        assertEquals("return a + b;", result);
    }

    @Test
    void testGenerateTestCases() {

        OllamaService ollamaService = mock(OllamaService.class);

        JavaFixSuggestionService service =
                new JavaFixSuggestionService(ollamaService);

        String result = service.generateTestCases(
                "sample Java code",
                "getRepositoryInfo"
        );

        assertTrue(result.contains("@Test"));
        assertTrue(result.contains("testGetRepositoryInfo"));
    }

    @Test
    void testNoTestTemplateAvailable() {

        OllamaService ollamaService = mock(OllamaService.class);

        JavaFixSuggestionService service =
                new JavaFixSuggestionService(ollamaService);

        String result = service.generateTestCases(
                "sample Java code",
                "unknownMethod"
        );

        assertEquals(
        	    "TEST_GENERATION_FAILED: AI returned an empty response.",
        	    result
        	);
    }
}