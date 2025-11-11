package com.bajaj.bajajwebhookchallenge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajwebhookchallengeApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajwebhookchallengeApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Bajaj Webhook Challenge Started ===");

        // Step 1: Send POST request to generate webhook
        String apiUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        Map<String, String> userDetails = new HashMap<>();
        userDetails.put("name", "Rajath B Kulal");
        userDetails.put("regNo", "U25UV22T040050");
        userDetails.put("email", "rajath.b.k@campusuvce.in");

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders postHeaders = new HttpHeaders();
        postHeaders.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> postEntity = new HttpEntity<>(userDetails, postHeaders);

        System.out.println("Generating webhook and token...");
        ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, postEntity, Map.class);
        System.out.println("API response: " + response.getBody());

        Map<String, Object> webhookData = response.getBody();
        String webhookUrl = (String) webhookData.get("webhook");
        String accessToken = (String) webhookData.get("accessToken");
        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        // Step 2: Solve SQL challenge assigned (Question 2 for even regNo)
        String finalQuery = "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME ORDER BY e1.EMP_ID DESC";
        System.out.println("Final SQL Query: " + finalQuery);

        // Step 3: Submit answer to webhook with JWT token
        HttpHeaders answerHeaders = new HttpHeaders();
        answerHeaders.setContentType(MediaType.APPLICATION_JSON);
        answerHeaders.set("Authorization", accessToken);

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> answerEntity = new HttpEntity<>(answerBody, answerHeaders);

        System.out.println("Submitting your solution...");
        ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, answerEntity, String.class);
        System.out.println("Submission Response: " + submitResponse.getBody());
        System.out.println("=== Challenge Completed Successfully ===");
    }
}
