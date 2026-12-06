const form = document.getElementById("chat-form");
const questionInput = document.getElementById("chat-question");
const messages = document.getElementById("chat-messages");
const sendButton = document.getElementById("chat-send");
const errorBox = document.getElementById("chat-error");

function appendMessage(role, text, sources) {
    const article = document.createElement("article");
    article.className = `chat-message ${role === "user" ? "user-message" : "assistant-message"}`;

    if (role !== "user") {
        const avatar = document.createElement("span");
        avatar.className = "message-avatar";
        avatar.textContent = "A";
        article.append(avatar);
    }

    const body = document.createElement("div");
    body.className = "message-body";
    const paragraph = document.createElement("p");
    paragraph.textContent = text;
    body.append(paragraph);

    if (Array.isArray(sources) && sources.length > 0) {
        const sourceHeading = document.createElement("strong");
        sourceHeading.className = "source-heading";
        sourceHeading.textContent = "Sources";
        body.append(sourceHeading);

        const sourceList = document.createElement("ul");
        sourceList.className = "source-list";
        sources.forEach((source) => {
            const item = document.createElement("li");
            const filename = typeof source.filename === "string" ? source.filename : "Hospital document";
            item.textContent = source.chunk === undefined
                ? filename
                : `${filename} · Chunk ${source.chunk}`;
            sourceList.append(item);
        });
        body.append(sourceList);
    }

    article.append(body);
    messages.append(article);
    messages.scrollTop = messages.scrollHeight;
    return article;
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const question = questionInput.value.trim();
    if (!question) {
        return;
    }

    errorBox.hidden = true;
    appendMessage("user", question);
    questionInput.value = "";
    questionInput.disabled = true;
    sendButton.disabled = true;
    sendButton.innerHTML = "<span>Sending</span><b aria-hidden=\"true\">…</b>";

    const loadingMessage = appendMessage("assistant", "Searching available hospital documents…");
    loadingMessage.classList.add("loading-message");

    try {
        const csrfToken = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
        const response = await fetch("/api/chat/ask", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify({ question })
        });

        if (response.status === 401) {
            window.location.assign("/login");
            return;
        }
        if (!response.ok) {
            throw new Error("The assistant could not complete your request. Please try again.");
        }

        const result = await response.json();
        loadingMessage.remove();
        appendMessage("assistant", result.answer, result.sources);
    } catch (error) {
        loadingMessage.remove();
        errorBox.textContent = error instanceof Error
            ? error.message
            : "The assistant could not complete your request. Please try again.";
        errorBox.hidden = false;
    } finally {
        questionInput.disabled = false;
        sendButton.disabled = false;
        sendButton.innerHTML = "<span>Send</span><b aria-hidden=\"true\">→</b>";
        questionInput.focus();
    }
});

questionInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter" && !event.shiftKey) {
        event.preventDefault();
        form.requestSubmit();
    }
});
