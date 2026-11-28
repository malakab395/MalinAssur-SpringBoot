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
        margin-bottom: 20px;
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
        padding: 24px;
    }
    .suggestions-block {
        margin-bottom: 20px;
        padding-bottom: 18px;
        border-bottom: 1px solid var(--sage-light);
    }
    .suggestions-title {
        font-size: .8rem;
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
        padding: 8px 14px;
        font: inherit;
        font-size: .85rem;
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
        gap: 14px;
        min-height: 240px;
        max-height: 420px;
        overflow-y: auto;
        padding: 16px;
        background: var(--cream);
        border: 1px solid var(--sage-light);
        border-radius: 12px;
        margin-bottom: 20px;
    }
    .chat-empty {
        margin: auto;
        text-align: center;
        color: var(--muted);
        font-size: .95rem;
        max-width: 480px;
    }
    .chat-bubble {
        max-width: 78%;
        padding: 12px 16px;
        border-radius: 12px;
        font-size: .94rem;
        line-height: 1.5;
        white-space: pre-wrap;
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
        border: 1px solid var(--sage-light);
        border-bottom-left-radius: 4px;
    }
    .chat-author {
        display: block;
        font-size: .74rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: .04em;
        margin-bottom: 4px;
        opacity: .8;
    }
    .chat-form {
        display: flex;
        gap: 12px;
        align-items: flex-end;
    }
    .chat-input-wrap {
        flex: 1;
    }
    .chat-input-wrap label {
        display: block;
        font-size: .8rem;
        letter-spacing: .06em;
        text-transform: uppercase;
        color: var(--sage-dark);
        margin-bottom: 6px;
    }
    .chat-input-wrap textarea {
        width: 100%;
        padding: 12px 14px;
        font: inherit;
        color: var(--text);
        background: #ffffff;
        border: 1px solid var(--sage-light);
        border-radius: 10px;
        resize: vertical;
        min-height: 54px;
        outline: none;
    }
    .chat-input-wrap textarea:focus {
        border-color: var(--sage);
        box-shadow: 0 0 0 3px rgba(125, 149, 119, .22);
    }
    .chat-send-btn {
        width: auto;
        padding: 14px 24px;
        white-space: nowrap;
    }
    @media (max-width: 640px) {
        .chat-form {
            flex-direction: column;
            align-items: stretch;
        }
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
                                            <c:out value="${msg.text}" />
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="chat-bubble chat-bubble-assistant">
                                            <span class="chat-author">Assistant Malin'Assur</span>
                                            <c:out value="${msg.text}" />
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>

                <form action="${pageContext.request.contextPath}/client/chatbot" method="post" class="chat-form">
                    <div class="chat-input-wrap">
                        <label for="question">Votre question (500 caractères max)</label>
                        <textarea id="question"
                                  name="question"
                                  maxlength="500"
                                  rows="2"
                                  placeholder="Ex. : Quels sont mes contrats actifs ?"
                                  required></textarea>
                    </div>
                    <button type="submit" class="btn chat-send-btn">Envoyer</button>
                </form>
            </section>
        </div>
    </main>
</div>

<%@ include file="../includes/footer.jsp" %>
