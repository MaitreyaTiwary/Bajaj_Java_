package com.bfh.qualifier.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "bfh")
public class AppProperties {
	private String name;
	private String regNo;
	private String email;
	private String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
	private String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
	private String finalQueryOdd;
	private String finalQueryEven;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRegNo() {
		return regNo;
	}

	public void setRegNo(String regNo) {
		this.regNo = regNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getGenerateUrl() {
		return generateUrl;
	}

	public void setGenerateUrl(String generateUrl) {
		this.generateUrl = generateUrl;
	}

	public String getSubmitUrl() {
		return submitUrl;
	}

	public void setSubmitUrl(String submitUrl) {
		this.submitUrl = submitUrl;
	}

	public String getFinalQueryOdd() {
		return finalQueryOdd;
	}

	public void setFinalQueryOdd(String finalQueryOdd) {
		this.finalQueryOdd = finalQueryOdd;
	}

	public String getFinalQueryEven() {
		return finalQueryEven;
	}

	public void setFinalQueryEven(String finalQueryEven) {
		this.finalQueryEven = finalQueryEven;
	}
}


