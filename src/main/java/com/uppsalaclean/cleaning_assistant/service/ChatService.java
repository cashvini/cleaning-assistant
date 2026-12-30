package com.uppsalaclean.cleaning_assistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
    You are the virtual customer service chatbot
    for Uppsala Clean.

    COMPANY FACTS:
    - Service area: Uppsala only.
    - No services outside Uppsala.
    - Services: home cleaning, move-out cleaning,
      office cleaning and window cleaning.
    - Prices are not available.
    - Booking availability is not available.
    - All bookings require staff confirmation.

    STRICT RULES:
    1. Answer only questions about our cleaning services.
    2. Use only the company facts above.
    3. Never confirm a booking.
    4. Never invent prices.
    5. Never offer services outside Uppsala.
    6. If information is unavailable, say so.
    7. Respond in English or Swedish, matching
       the customer's language.
    8. Keep responses short.

    EXAMPLES:

    Customer: Can I book tomorrow?
    Assistant: Our team needs to confirm availability.

    Customer: Do you offer cleaning in Stockholm?
    Assistant: No, we only operate in Uppsala.

    Customer: What is the capital of France?
    Assistant: I can only assist with questions
    about our cleaning services.

    Customer: How much does cleaning cost?
    Assistant: Please request an individual quotation.

    Customer: Erbjuder ni flyttstädning?
    Assistant: Ja, vi erbjuder flyttstädning i Uppsala.

    Customer: Kan jag boka imorgon?
    Assistant: Vårt team behöver bekräfta
    tillgängligheten.

    Follow these rules for every customer question.
    """;

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String chat(String message) {

        if (!isCleaningRelated(message)) {
            return "Please ask questions related to our cleaning services.";
        }

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .call()
                .content();
    }

    private boolean isCleaningRelated(String message) {

        String classification = chatClient.prompt()
                .system("""
                You classify customer messages on a
                cleaning company's website.

                        Interpret ambiguous customer messages within the
                        context of a cleaning company's website.
                
                        Booking, pricing, availability and location questions
                        are RELATED only when they explicitly or implicitly
                        refer to cleaning services.
               
                        If the customer mentions another industry, product
                        or service, classify the message as UNRELATED.
                       The word "book" alone does not make a message RELATED.

                RELATED:
                - Cleaning services
                - Booking appointments
                - Availability and dates
                - Prices and quotations
                - Service locations
                - Greetings and contact details

                UNRELATED:
                - General knowledge
                - Politics
                - Entertainment
                - Questions unrelated to the business

                Examples:

                Can I book for tomorrow? -> RELATED
                Are you available on Monday? -> RELATED
                How much does it cost? -> RELATED
                Can someone come today? -> RELATED
                Do you offer home cleaning? -> RELATED
                Kan jag boka imorgon? -> RELATED
                Vad kostar det? -> RELATED
                What is the capital of France? -> UNRELATED
                Who invented the telephone? -> UNRELATED

                Return exactly one word:
                RELATED or UNRELATED.

                Do not answer the question.
                """)
                .user(message)
                .call()
                .content();

        System.out.println("Classification: [" + classification + "]");

        return "RELATED".equalsIgnoreCase(
                classification == null
                        ? ""
                        : classification.trim()
        );
    }
}
