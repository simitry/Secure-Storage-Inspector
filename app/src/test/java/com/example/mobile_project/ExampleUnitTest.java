package com.example.mobile_project;

import com.example.mobile_project.classifier.RegexClassifier;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void classifier_detectsSensitiveValuesInsideText() {
        RegexClassifier classifier = new RegexClassifier();

        assertEquals("EMAIL", classifier.classify("user_email=admin@internal.com"));
        assertEquals("API_KEY/TOKEN", classifier.classify("api_key=fake_example_token_12345"));
        assertEquals("PASSWORD", classifier.classify("password=12345"));
        assertEquals("HEALTH_DATA", classifier.classify("patient diagnosis: asthma"));
    }
}
