package com.bfh.qualifier.service;

import com.bfh.qualifier.config.AppProperties;
import com.bfh.qualifier.model.GenerateWebhookRequest;
import com.bfh.qualifier.model.GenerateWebhookResponse;
import com.bfh.qualifier.model.SubmitSolutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class QualifierRunner implements CommandLineRunner {
	private static final Logger log = LoggerFactory.getLogger(QualifierRunner.class);

	private final RestTemplate restTemplate;
	private final AppProperties properties;

	public QualifierRunner(RestTemplate restTemplate, AppProperties properties) {
		this.restTemplate = restTemplate;
		this.properties = properties;
	}

	@Override
	public void run(String... args) {
		log.info("Starting Qualifier flow");

		GenerateWebhookRequest payload = new GenerateWebhookRequest(
			properties.getName(),
			properties.getRegNo(),
			properties.getEmail()
		);

		log.info("Requesting webhook at {}", properties.getGenerateUrl());
		GenerateWebhookResponse response = restTemplate.postForObject(
			properties.getGenerateUrl(),
			payload,
			GenerateWebhookResponse.class
		);

		if (response == null || response.getWebhook() == null || response.getAccessToken() == null) {
			log.error("Invalid response from generateWebhook API");
			return;
		}

		log.info("Received webhook URL and access token");

		// Decide which final query to use based on last two digits of regNo parity
		String regNo = properties.getRegNo() == null ? "" : properties.getRegNo().trim();
		String digits = regNo.replaceAll("\\D", "");
		int lastTwo = 0;
		if (!digits.isEmpty()) {
			String tail = digits.length() >= 2 ? digits.substring(digits.length() - 2) : digits;
			try {
				lastTwo = Integer.parseInt(tail);
			} catch (NumberFormatException ignored) {}
		}
		boolean isOdd = (lastTwo % 2) == 1;
		String finalQuery = isOdd ? properties.getFinalQueryOdd() : properties.getFinalQueryEven();

		if (finalQuery == null || finalQuery.isBlank()) {
			log.error("Final SQL query is not configured for {} registration number (last two digits: {}). Please set {} in application.yml",
				isOdd ? "ODD" : "EVEN", lastTwo, isOdd ? "bfh.finalQueryOdd" : "bfh.finalQueryEven");
			return;
		}

		// Construct and send submission to the provided test webhook endpoint
		String submitEndpoint = properties.getSubmitUrl();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", response.getAccessToken());
		SubmitSolutionRequest body = new SubmitSolutionRequest(finalQuery);
		HttpEntity<SubmitSolutionRequest> entity = new HttpEntity<>(body, headers);

		log.info("Submitting final query to {}", submitEndpoint);
		try {
			String submitResponse = restTemplate.postForObject(
				submitEndpoint,
				entity,
				String.class
			);
			log.info("Submission response: {}", submitResponse);
		} catch (Exception e) {
			log.error("Submission failed", e);
		}
	}
}


