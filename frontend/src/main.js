import { marked } from "marked";
import DOMPurify from "dompurify";

import "./style.css";

const chatContainer = document.getElementById("chat-container");
const chatForm = document.getElementById("chat-form");
const messageInput = document.getElementById("message-input");
const sendButton = document.getElementById("send-button");
const sendIcon = sendButton.querySelector("i");
const spinner = sendButton.querySelector(".spinner-border");

// --- Configuration ---
// The endpoint for the SSE chat API.
const API_ENDPOINT = "http://localhost:8081/api/ai/chat";

// A static memoryId for the conversation
// In a real application, you might manage this ID dynamically.
const MEMORY_ID = 123;

// Add a submit event listener to the chat form.
chatForm.addEventListener("submit", (e) => {
	e.preventDefault();
	const userInput = messageInput.value.trim();
	if (userInput) {
		sendMessage(userInput);
		messageInput.value = "";
	}
});

/**
 * Sends a message to the backend and handles the streaming response.
 * @param {string} message - The message text from the user.
 */
function sendMessage(message) {
	// 1. Display the user's message immediately in the UI.
	appendMessage(message, "user");

	// 2. Disable the form to prevent multiple submissions while waiting for a response.
	setLoadingState(true);

	// 3. Create a new placeholder element for the bot's response.
	// This element will be filled with content as it streams in.
	const botMessageElement = createBotMessageElement();

	// 4. Establish a connection to the SSE endpoint.
	// The browser's native `EventSource` is the ideal tool for handling SSE.
	// It automatically handles connection, parsing, and reconnection logic.
	const url = `${API_ENDPOINT}?memoryId=${MEMORY_ID}&message=${encodeURIComponent(
		message
	)}`;
	const eventSource = new EventSource(url);

	let fullResponse = "";

	// 5. Listen for the 'message' event from the server.
	eventSource.onmessage = (event) => {
		// SSE can sometimes send heartbeat messages that are empty.
		if (!event.data) return;

		console.log("Received data:", event.data);

		// Append the new chunk of data to the full response string.
		// Convert non-breaking spaces back to regular spaces for proper wrapping
		fullResponse += event.data.replace(/\u00A0/g, ' ');

		// Render the accumulated markdown content to HTML.
		// `DOMPurify` is used to sanitize the HTML, preventing XSS attacks.
		botMessageElement.innerHTML = DOMPurify.sanitize(
			marked.parse(fullResponse)
		);

		// Keep the chat scrolled to the latest message.
		scrollToBottom();
	};

	// Handle the custom "complete" event from the server
	eventSource.addEventListener("complete", (event) => {
		console.log("Stream completed successfully:", event.data);
		eventSource.close(); // Manually close the connection
		setLoadingState(false); // Re-enable the form
	});

	// 6. Handle any errors with the connection.
	eventSource.onerror = (err) => {
		console.error("EventSource failed:", err);
		// Display an error message in the bot's response bubble.
		botMessageElement.innerHTML =
			'<p class="text-danger">Sorry, something went wrong. Please try again.</p>';
		eventSource.close(); // Close the connection on error.
		setLoadingState(false); // Re-enable the form.
	};

	// Note: The 'open' event fires when the connection is established.
	// We don't need to handle it here, but it's available.
	// eventSource.onopen = () => console.log('Connection opened.');
}

/**
 * Creates and appends a message bubble to the chat container.
 * @param {string} text - The message content.
 * @param {'user' | 'bot'} sender - The sender of the message.
 */
function appendMessage(text, sender) {
	const messageWrapper = document.createElement("div");
	messageWrapper.className = `message ${sender}`;

	const messageContent = document.createElement("div");
	messageContent.className = "message-content";
	messageContent.textContent = text;

	messageWrapper.appendChild(messageContent);
	chatContainer.appendChild(messageWrapper);
	scrollToBottom();
}

/**
 * Creates a placeholder element for the bot's streaming response.
 * @returns {HTMLElement} The content element of the bot's message bubble.
 */
function createBotMessageElement() {
	const messageWrapper = document.createElement("div");
	messageWrapper.className = "message bot";

	const messageContent = document.createElement("div");
	messageContent.className = "message-content";
	// Add a subtle pulsing animation to indicate the bot is "typing".
	messageContent.innerHTML = '<div class="typing-indicator"></div>';

	messageWrapper.appendChild(messageContent);
	chatContainer.appendChild(messageWrapper);
	scrollToBottom();

	return messageContent; // Return the inner div for direct content updates.
}

/**
 * Toggles the loading state of the UI (disables input and shows a spinner).
 * @param {boolean} isLoading - Whether to enter or exit the loading state.
 */
function setLoadingState(isLoading) {
	messageInput.disabled = isLoading;
	sendButton.disabled = isLoading;

	if (isLoading) {
		sendIcon.classList.add("d-none");
		spinner.classList.remove("d-none");
	} else {
		sendIcon.classList.remove("d-none");
		spinner.classList.add("d-none");
	}
}

/**
 * Scrolls the chat container to the bottom to show the most recent messages.
 */
function scrollToBottom() {
	chatContainer.scrollTop = chatContainer.scrollHeight;
}
