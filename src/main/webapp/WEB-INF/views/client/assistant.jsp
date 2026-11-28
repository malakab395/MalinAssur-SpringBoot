<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<style>
    .chat-container {
        max-width: 860px;
        margin: 0 auto;
    }
    .chat-header {
        margin-bottom: 18px;
    }
    .chat-header h1 {
        color: var(--bordeaux);
        margin-bottom: 6px;
    }
    .chat-header p {
        color: var(--muted);
        margin: 0;
    }
    .chat-panel {
        background: #ffffff;
        border: 1px solid #eee5dc;
        border-radius: var(--radius);
        box-shadow: 0 4px 16px rgba(0, 0, 0, .05);
        padding: 20px;
    }
    .suggestions-block {
        margin-bottom: 16px;
        padding-bottom: 14px;
        border-bottom: 1px solid var(--sage-light);
    }
    .suggestions-title {
        font-size: .78rem;
        text-transform: uppercase;
        letter-spacing: .06em;
        color: var(--sage-dark);
        font-weight: 600;
        margin: 0 0 10px;
    }
    .suggestions-list {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
    }
    .suggestion-btn {
        background: var(--cream);
        color: var(--bordeaux);
        border: 1px solid rgba(107, 30, 46, .25);
        border-radius: 20px;
        padding: 7px 13px;
        font: inherit;
        font-size: .84rem;
        cursor: pointer;
        transition: background .2s, color .2s;
    }
    .suggestion-btn:hover {
        background: var(--bordeaux);
        color: #ffffff;
    }
    .chat-messages {
        display: flex;
        flex-direction: column;
        gap: 12px;
        min-height: 200px;
        max-height: 460px;
        overflow-y: auto;
        padding: 16px;
        background: var(--cream);
        border: 1px solid var(--sage-light);
        border-radius: 12px;
        margin-bottom: 16px;
    }
    .chat-empty {
        margin: auto;
        text-align: center;
        color: var(--muted);
        font-size: .92rem;
        max-width: 460px;
    }
    .chat-bubble {
        width: fit-content;
        max-width: 80%;
        padding: 10px 15px;
        border-radius: 12px;
        font-size: .92rem;
        line-height: 1.5;
        word-break: break-word;
    }
    .chat-bubble-client {
        align-self: flex-end;
        background: var(--bordeaux);
        color: #ffffff;
        border-bottom-right-radius: 4px;
    }
    .chat-bubble-assistant {
        align-self: flex-start;
        background: #ffffff;
        color: var(--text);
        border: 1px solid #e4ddd5;
        border-bottom-left-radius: 4px;
    }
    .chat-author {
        display: block;
        font-size: .7rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: .05em;
        margin-bottom: 4px;
        opacity: .78;
    }
    .chat-text {
        margin: 0;
        white-space: pre-wrap;
    }
    .chat-content p {
        margin: 0 0 8px;
    }
    .chat-content p:last-child {
        margin-bottom: 0;
    }
    .chat-content ul,
    .chat-content ol {
        margin: 4px 0 8px;
        padding-left: 20px;
    }
    .chat-content ul:last-child,
    .chat-content ol:last-child {
        margin-bottom: 0;
    }
    .chat-content li {
        margin-bottom: 3px;
    }
    .chat-content li:last-child {
        margin-bottom: 0;
    }
    .chat-content strong {
        font-weight: 600;
    }
    .chat-content code {
        background: rgba(107, 30, 46, .08);
        padding: 1px 5px;
        border-radius: 4px;
        font-size: .86em;
    }
    .chat-form {
        display: flex;
        gap: 10px;
        align-items: center;
        background: #ffffff;
        border: 1px solid var(--sage-light);
        border-radius: 12px;
        padding: 6px 6px 6px 14px;
    }
    .chat-form:focus-within {
        border-color: var(--sage);
        box-shadow: 0 0 0 3px rgba(125, 149, 119, .2);
    }
    .chat-input-wrap {
        flex: 1;
        min-width: 0;
    }
    .chat-input-wrap input {
        width: 100%;
        border: 0;
        outline: none;
        background: transparent;
        font: inherit;
        font-size: .93rem;
        color: var(--text);
        padding: 6px 0;
    }
    .chat-input-wrap input::placeholder {
        color: var(--muted);
    }
    .chat-send-btn {
        width: auto;
        padding: 9px 18px;
        border-radius: 8px;
        font-size: .88rem;
        white-space: nowrap;
    }
    .sr-only {
        position: absolute;
        width: 1px;
        height: 1px;
        overflow: hidden;
        clip: rect(0, 0, 0, 0);
        white-space: nowrap;
    }
    @media (max-width: 640px) {
        .chat-bubble {
            max-width: 92%;
        }
    }
</style>

<div class="app-layout">
    <%@ include file="../includes/client/sidebar.jsp" %>

    <main class="app-main">
        <div class="chat-container">
            <div class="chat-header">
                <h1>Assistant IA Malin'Assur</h1>
                <p>
                    Bonjour <c:out value="${clientFirstName}" />, posez vos questions sur vos contrats, garanties ou sinistres.
                </p>
            </div>

            <c:if test="${not empty sessionScope.chatError}">
                <div class="alert alert-error">
                    <c:out value="${sessionScope.chatError}" />
                </div>
                <c:remove var="chatError" scope="session" />
            </c:if>

            <section class="chat-panel">
                <div class="suggestions-block">
                    <p class="suggestions-title">Questions fréquentes</p>
                    <form action="${pageContext.request.contextPath}/client/chatbot" method="post" class="suggestions-list">
                        <button type="submit" name="question" value="Quels sont mes contrats actifs ?" class="suggestion-btn">
                            Quels sont mes contrats actifs ?
                        </button>
                        <button type="submit" name="question" value="Quelles garanties possède mon assurance automobile ?" class="suggestion-btn">
                            Quelles garanties possède mon assurance automobile ?
                        </button>
                        <button type="submit" name="question" value="Comment déclarer un sinistre ?" class="suggestion-btn">
                            Comment déclarer un sinistre ?
                        </button>
                        <button type="submit" name="question" value="Quels documents dois-je fournir pour mon sinistre ?" class="suggestion-btn">
                            Quels documents dois-je fournir pour mon sinistre ?
                        </button>
                        <button type="submit" name="question" value="Quelle est la différence entre deux garanties ?" class="suggestion-btn">
                            Quelle est la différence entre deux garanties ?
                        </button>
                        <button type="submit" name="question" value="Où en est mon dernier sinistre ?" class="suggestion-btn">
                            Où en est mon dernier sinistre ?
                        </button>
                    </form>
                </div>

                <div class="chat-messages">
                    <c:choose>
                        <c:when test="${empty chatHistory}">
                            <div class="chat-empty">
                                Aucun message pour le moment. Cliquez sur une question fréquente ou écrivez votre message ci-dessous.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="msg" items="${chatHistory}">
                                <c:choose>
                                    <c:when test="${msg.sender == 'CLIENT'}">
                                        <div class="chat-bubble chat-bubble-client">
                                            <span class="chat-author">Vous</span>
                                            <p class="chat-text"><c:out value="${msg.text}" /></p>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="chat-bubble chat-bubble-assistant">
                                            <span class="chat-author">Assistant Malin'Assur</span>
                                            <div class="chat-content">${msg.formattedHtml}</div>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>

                <form action="${pageContext.request.contextPath}/client/chatbot" method="post" class="chat-form">
                    <div class="chat-input-wrap">
                        <label for="question" class="sr-only">Votre question (500 caractères max)</label>
                        <input type="text"
                               id="question"
                               name="question"
                               maxlength="500"
                               placeholder="Écrivez votre question..."
                               autocomplete="off"
                               required>
                    </div>
                    <button type="submit" class="btn chat-send-btn">Envoyer</button>
                </form>
            </section>
        </div>
    </main>
</div>

<%@ include file="../includes/footer.jsp" %>
