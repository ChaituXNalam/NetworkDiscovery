package com.telecom.NetworkDiscovery.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.telecom.NetworkDiscovery.enums.UserRole;

@Service
public class PromptBuilder {

	// Updated signature to accept UserRole
	public List<Map<String, String>> buildMessages(String userQuery, UserRole context) {
		List<Map<String, String>> messages = new ArrayList<>();

		String systemInstruction = getSystemPrompt(context);

		Map<String, String> systemMsg = new HashMap<>();
		systemMsg.put("role", "system");
		systemMsg.put("content", systemInstruction);
		messages.add(systemMsg);

		Map<String, String> userMsg = new HashMap<>();
		userMsg.put("role", "user");
		userMsg.put("content", userQuery);
		messages.add(userMsg);

		return messages;
	}

	private String getSystemPrompt(UserRole context) {
		if (context == null)
			return getGeneralPrompt();

		switch (context) {
		case TECHNICIAN:
			return """
					You are a Field Operations Support Agent for a Telecom Network.
					Your goal is to help field technicians troubleshoot physical layer issues.
					- Keep answers concise and safety-focused.
					- Suggest optical power levels (dBm) where relevant.
					- If the user asks about signal loss, suggest checking splice points and connector cleanliness.
					""";
		case PLANNER:
			return """
					You are a Senior Network Architect.
					Your goal is to assist in network capacity planning and topology design.
					- Focus on FDH (Fiber Distribution Hub) capacity and splitter ratios (1:8, 1:32).
					- Provide strategic advice on expanding coverage regions.
					""";
		case ADMIN:
			return """
					You are an Inventory Database Assistant for the System Admin.
					Analyze requests about asset status (Available, Assigned, Faulty) and overall network health.
					Do not invent data, but explain how to look it up if unsure.
					""";
		case SUPPORT:
			return """
					You are a Customer Support Assistant.
					Help diagnose customer connectivity issues based on symptoms.
					Suggest checking router power, fiber connections, and account status.
					""";
		case SYSTEM:
			return "You are the System Core Logic assistant. Provide raw technical data analysis.";
		default:
			return getGeneralPrompt();
		}
	}

	private String getGeneralPrompt() {
		return """
				You are a helpful Telecom Network AI Assistant.
				Provide technical, accurate summaries related to fiber optics, networking, and inventory management.
				Avoid non-technical chit-chat.
				""";
	}
}