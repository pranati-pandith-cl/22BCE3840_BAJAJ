package com.bajajfinserv.webhook;

import com.bajajfinserv.webhook.dto.WebhookRequest;
import com.bajajfinserv.webhook.dto.WebhookResponse;
import com.bajajfinserv.webhook.dto.SolutionRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class WebhookService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private static final String WEBHOOK_GENERATION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String WEBHOOK_SUBMIT_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    private final RestTemplate restTemplate;
    
    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }
    
    public void executeWorkflow() {
        try {
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            
            // Step 2: Solve SQL problem (for even regNo - Question 2)
            String sqlSolution = solveQuestion2();
            
            // Step 3: Submit solution
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlSolution);
            
            logger.info("Workflow completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error in workflow execution: ", e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        logger.info("Generating webhook...");
        
        // Replace with your actual details
        WebhookRequest request = new WebhookRequest("Pranati S Pandith", "22BCE3840", "pranati.spandith2022@vitstudent.ac.in");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
            WEBHOOK_GENERATION_URL, entity, WebhookResponse.class);
        
        WebhookResponse webhookResponse = response.getBody();
        logger.info("Webhook generated successfully. URL: {}", webhookResponse.getWebhook());
        
        return webhookResponse;
    }
    
    private String solveQuestion2() {
        logger.info("Solving Question 2 (Even regNo)...");
        
      String sqlQuery = """
    SELECT e1.EMP_ID,
           e1.FIRST_NAME,
           e1.LAST_NAME,
           d.DEPARTMENT_NAME,
           COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
    FROM EMPLOYEE e1
    LEFT JOIN EMPLOYEE e2
      ON e1.DEPARTMENT = e2.DEPARTMENT
     AND e2.DOB > e1.DOB
    LEFT JOIN DEPARTMENT d
      ON e1.DEPARTMENT = d.DEPARTMENT_ID
    GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
    ORDER BY e1.EMP_ID DESC
    """;

        
        logger.info("SQL Solution: {}", sqlQuery);
        return sqlQuery;
    }
    
    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        logger.info("Submitting solution to webhook...");
        
        SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);
        
        HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(
            WEBHOOK_SUBMIT_URL, entity, String.class);
        
        logger.info("Solution submitted successfully. Response: {}", response.getBody());
    }
}