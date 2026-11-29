package com.exp.aiservice.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.exp.aiservice.dto.UserContext;
import com.exp.aiservice.tool.ExpenseTool;

import lombok.extern.slf4j.Slf4j;

@RequestMapping("/api/v1/aiservice")
@RestController
@Slf4j
public class ExpenseAnalyserController {

	private ChatClient chatClient;
	private ExpenseTool expenseTool;
	private UserContext userContext;

	public ExpenseAnalyserController(@Qualifier("expenseAnalyseClient") ChatClient chatClient, ExpenseTool expenseTool,
			UserContext userContext) {

		this.chatClient = chatClient;
		this.expenseTool = expenseTool;
		this.userContext = userContext;

	}

	@GetMapping("/analyse")
	public String expenseAnalyse(@RequestParam String message, @RequestHeader(name = "X-UserId") String userId) {

		log.info("Coming here to analyse the spending :: for the user " + userId);

		userContext.setUserId(userId);

		return chatClient.prompt()
				// .tools(expenseTool)
				// .user(message)

				.user(u -> u.text("user message {userMessage} \n\n  Result data  {resultData}")
						.param("userMessage", message).param("resultData", expenseTool.expenseAnalyse(userId))

				)

				.call().content();

	}

}
