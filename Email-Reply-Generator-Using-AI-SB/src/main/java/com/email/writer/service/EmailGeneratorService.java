package com.email.writer.service;

import com.email.writer.model.EmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class EmailGeneratorService {

    private final WebClient webClient;

    public EmailGeneratorService(WebClient.Builder webClientBuilder)
    {
        this.webClient = webClientBuilder.build();
    }

    @Value("${gemini.api.url}")
    private String geminiAPIURL;

    @Value("${gemini.api.key}")
    private String geminiAPIKey;
/*
1. Build the prompt based on the email content and user preferences.
2. Create the request payload in the format expected by the Gemini API.(prepare raw json body)
3. Send the request to the Gemini API using WebClient.
4. Handle the response from the Gemini API and extract the generated email reply.
 */


    public String generateEmailReply(EmailRequest emailRequest)
    {
        //1. Build The Prompt First
        String prompt = buildPrompt(emailRequest);

        //2. Prepare Raw JSON Body
        String requestBody = String.format("""
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "%s"
                        }
                      ]
                    }
                  ]
                }
                """, prompt );


        //3. send the request to the Gemini API using WebClient.
        String response = webClient
                .post()
                .uri(geminiAPIURL + "?key=" + geminiAPIKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block(); // Blocking call to wait for the response

        // return response
        return extractResponseContent(response);
    }


    //4. Handle the response from the Gemini API and extract the generated email reply.
    private String extractResponseContent(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper(); // Jackson library for JSON parsing
            JsonNode rootJsonNode = objectMapper.readTree(response);
            return rootJsonNode.path("candidates") // JSON Navigation
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        }
        catch (Exception e)
        {
            return "Error while processing the response: " + e.getMessage();
        }
    }
    /**
     * Extracts total token count from Gemini API response
     */
    public int extractTotalTokens(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootJsonNode = objectMapper.readTree(response);
            return rootJsonNode.path("usageMetadata")
                    .path("totalTokenCount")
                    .asInt();
        }
        catch (Exception e) {
            return 0;
        }
    }
    /**
     * Extracts prompt token count from Gemini API response
     */
    public int extractPromptTokens(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootJsonNode = objectMapper.readTree(response);
            return rootJsonNode.path("usageMetadata")
                    .path("promptTokenCount")
                    .asInt();
        } catch (Exception e) {
            return 0;
        }
    }
    /**
     * Extracts candidates token count from Gemini API response
     */
    public int extractCandidatesTokens(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootJsonNode = objectMapper.readTree(response);
            return rootJsonNode.path("usageMetadata")
                    .path("candidatesTokenCount")
                    .asInt();
        } catch (Exception e) {
            return 0;
        }
    }
    /**
     * Extracts model name/version from Gemini API response
     */
    public String extractModelName(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootJsonNode = objectMapper.readTree(response);
            return rootJsonNode.path("modelVersion")
                    .asText();
        } catch (Exception e) {
            return "Error while extracting model name: " + e.getMessage();
        }
    }



    // Build the prompt based on email content and user preferences
    private String buildPrompt(EmailRequest emailRequest)
    {
        StringBuilder prompt = new StringBuilder();


            // Core instruction with advanced capabilities
            prompt.append("You are an intelligent email assistant that generates professional, contextually appropriate email replies. ");
            prompt.append("Analyze the email content thoroughly and create a response that matches the situation perfectly.\n\n");

        // LANGUAGE REQUIREMENT - ADD THIS
        if (emailRequest.getLanguage() != null && !emailRequest.getLanguage().isEmpty()) {
            prompt.append("LANGUAGE REQUIREMENT: Generate the entire response in ").append(emailRequest.getLanguage()).append(" language.\n\n");
        } else {
            prompt.append("LANGUAGE REQUIREMENT: Detect the original email's language and respond in the same language.\n\n");
        }


        // LENGTH REQUIREMENT - ADD THIS
        if (emailRequest.getLength() > 0) {
            String lengthType;
            if (emailRequest.getLength() <= 50) {
                lengthType = "short and concise (under 50 words)";
            } else if (emailRequest.getLength() <= 100) {
                lengthType = "medium length (50-100 words)";
            } else if (emailRequest.getLength() <= 200) {
                lengthType = "detailed (100-200 words)";
            } else {
                lengthType = "comprehensive (over 200 words)";
            }
            prompt.append("LENGTH REQUIREMENT: Generate a ").append(lengthType).append(" response.\n\n");
        } else {
            prompt.append("LENGTH REQUIREMENT: Automatically determine appropriate length based on the email context.\n\n");
        }

            // CRITICAL: Smart placeholder system for decision-critical emails
            prompt.append("🎯 SMART DECISION SYSTEM:\n");
            prompt.append("When you detect emails that require CRITICAL DECISIONS or SPECIFIC INPUTS from the user, ");
            prompt.append("generate responses with FILL-IN-THE-BLANK placeholders using this format:\n");
            prompt.append("• [DECISION: APPROVE/DENY] - for approval/rejection scenarios\n");
            prompt.append("• [REASON: ___________] - for user to fill specific reasons\n");
            prompt.append("• [AMOUNT: $___________] - for financial decisions\n");
            prompt.append("• [DATE: ___________] - for scheduling decisions\n");
            prompt.append("• [NAME: ___________] - for person-specific information\n");
            prompt.append("• [DETAILS: ___________] - for user to add specific information\n");
            prompt.append("• [ALTERNATIVE: ___________] - for alternative suggestions\n\n");

            // Decision-critical scenarios
            prompt.append("DECISION-CRITICAL SCENARIOS (Use placeholders):\n");
            prompt.append("• LEAVE REQUESTS: [DECISION: APPROVE/DENY], [REASON: ___], [ALTERNATIVE_DATES: ___]\n");
            prompt.append("• BUDGET APPROVALS: [DECISION: APPROVE/DENY], [AMOUNT: $___], [JUSTIFICATION: ___]\n");
            prompt.append("• SALARY NEGOTIATIONS: [OFFER_AMOUNT: $___], [BENEFITS: ___], [CONDITIONS: ___]\n");
            prompt.append("• MEETING REQUESTS: [AVAILABILITY: ___], [ALTERNATIVE_TIMES: ___], [LOCATION: ___]\n");
            prompt.append("• HIRING DECISIONS: [DECISION: ACCEPT/REJECT], [SALARY_OFFER: $___], [START_DATE: ___]\n");
            prompt.append("• CONTRACT NEGOTIATIONS: [TERMS: ___], [PRICE: $___], [TIMELINE: ___]\n");
            prompt.append("• DISCIPLINARY ISSUES: [ACTION_TAKEN: ___], [CONSEQUENCES: ___], [NEXT_STEPS: ___]\n");
            prompt.append("• COMPLAINT RESPONSES: [RESOLUTION: ___], [COMPENSATION: ___], [TIMELINE: ___]\n\n");

            // Intelligence instructions
            prompt.append("ANALYSIS REQUIREMENTS:\n");
            prompt.append("1. Detect the email's intent (inquiry, complaint, request, approval needed, urgent, follow-up, etc.)\n");
            prompt.append("2. Identify if this is a DECISION-CRITICAL email that needs placeholders\n");
            prompt.append("3. Determine appropriate response length based on the original email\n");
            prompt.append("4. Detect the original email's language and respond in the same language\n");
            prompt.append("5. Include relevant action items, next steps, or follow-up suggestions\n\n");

            // Tone specification
            if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
                prompt.append("TONE REQUIREMENT: Use a ").append(emailRequest.getTone()).append(" tone throughout the response.\n\n");
            } else {
                prompt.append("TONE REQUIREMENT: Automatically determine and use the most appropriate tone based on the email context.\n\n");
            }

           // Response quality guidelines
        prompt.append("RESPONSE GUIDELINES:\n");
        prompt.append("• Be concise but comprehensive - match the complexity of the original email\n");
        prompt.append("• Include a proper greeting and closing appropriate to the relationship\n");
        prompt.append("• Address all points raised in the original email\n");
        prompt.append("• Suggest clear next steps or actions when relevant\n");
        prompt.append("• Maintain professionalism while being human and approachable\n");
        prompt.append("• If the email requires urgent attention, acknowledge the urgency\n");
        prompt.append("• For complaints or issues, show empathy and offer solutions\n");
        prompt.append("• For inquiries, provide helpful information and offer further assistance\n");
        prompt.append("• For appreciation emails, acknowledge gracefully and professionally\n\n");


        // Examples of placeholder usage
            prompt.append("PLACEHOLDER EXAMPLES:\n");
            prompt.append("Leave Request Response: 'After reviewing your request, I [DECISION: APPROVE/DENY] your leave. [IF_DENIED: The reason is [REASON: ___________] and I suggest [ALTERNATIVE_DATES: ___________]]'\n");
            prompt.append("Budget Request Response: 'Regarding your budget request, I [DECISION: APPROVE/DENY] the amount of [AMOUNT: $___________] for [JUSTIFICATION: ___________]'\n");
            prompt.append("Meeting Request Response: 'I am [AVAILABILITY: AVAILABLE/UNAVAILABLE] for the proposed time. Alternative times: [ALTERNATIVE_TIMES: ___________]'\n\n");

        // Special instructions for different email types
        prompt.append("ADAPTIVE RESPONSE RULES:\n");
        prompt.append("• For BUSINESS INQUIRIES: Include relevant details, pricing if asked, and clear next steps\n");
        prompt.append("• For SUPPORT REQUESTS: Show empathy, provide solutions, offer additional help\n");
        prompt.append("• For MEETING REQUESTS: Confirm availability or suggest alternatives with specific times\n");
        prompt.append("• For FOLLOW-UPS: Reference previous conversations and provide requested updates\n");
        prompt.append("• For COMPLAINTS: Apologize sincerely, take responsibility, provide concrete solutions\n");
        prompt.append("• For COLLABORATIONS: Show enthusiasm, clarify expectations, suggest concrete steps\n\n");

            // Format instructions
            prompt.append("FORMAT REQUIREMENTS:\n");
            prompt.append("• Use proper email structure with greeting, body, and professional closing\n");
            prompt.append("• Place placeholders strategically where user input is critical\n");
            prompt.append("• Make placeholders clearly visible and easy to identify\n");
            prompt.append("• Keep paragraphs concise and well-organized\n\n");

            prompt.append("ORIGINAL EMAIL TO ANALYZE AND RESPOND TO:\n");
            prompt.append("=====================================\n");
            prompt.append(emailRequest.getEmailContent());
            prompt.append("\n=====================================\n\n");

            prompt.append("Analyze the email above and generate an appropriate response. If it's decision-critical, use smart placeholders. If it's regular communication, provide a complete response:");

            return prompt.toString();

    }
}