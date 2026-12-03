let chatConversationId = null;

function initChatbot() {
    if (document.getElementById('chatbotFab')) return;

    const fab = document.createElement('button');
    fab.id = 'chatbotFab';
    fab.className = 'chatbot-fab';
    fab.title = 'Ask AgriCycle AI';
    fab.innerHTML = '<i class="fas fa-robot"></i>';
    fab.onclick = toggleChatbot;

    const win = document.createElement('div');
    win.id = 'chatbotWindow';
    win.className = 'chatbot-window';
    win.innerHTML = `
        <div class="chatbot-header">
            <span><i class="fas fa-robot"></i> AgriCycle AI</span>
            <div style="display:flex;gap:10px;">
                <button onclick="clearChat()" style="background:none;border:none;color:white;cursor:pointer;" title="Clear Chat"><i class="fas fa-trash"></i></button>
                <button onclick="toggleChatbot()" style="background:none;border:none;color:white;cursor:pointer;" title="Close"><i class="fas fa-times"></i></button>
            </div>
        </div>
        <div id="chatMessages" class="chatbot-messages">
            <div class="chat-msg assistant">Hello! I am AgriCycle AI. Ask me about available crops, agricultural waste, nearby buyers/sellers, or your orders!</div>
        </div>
        <div class="chatbot-input-area">
            <input type="text" id="chatInput" placeholder="Ask AgriCycle AI..." onkeydown="if(event.key==='Enter') sendChatMessage()">
            <button class="btn btn-primary btn-sm" onclick="sendChatMessage()"><i class="fas fa-paper-plane"></i></button>
        </div>
    `;

    document.body.appendChild(fab);
    document.body.appendChild(win);
}

function toggleChatbot() {
    const win = document.getElementById('chatbotWindow');
    if (win) win.classList.toggle('show');
}

function clearChat() {
    chatConversationId = null;
    const box = document.getElementById('chatMessages');
    if (box) {
        box.innerHTML = '<div class="chat-msg assistant">Chat cleared. How can I help you today?</div>';
    }
}

async function sendChatMessage() {
    const input = document.getElementById('chatInput');
    const box = document.getElementById('chatMessages');
    const text = input.value.trim();
    if (!text) return;

    input.value = '';
    appendChatMsg(box, text, 'user');

    const loader = document.createElement('div');
    loader.className = 'chat-msg assistant';
    loader.textContent = 'Thinking...';
    box.appendChild(loader);
    box.scrollTop = box.scrollHeight;

    try {
        const res = await authFetch('/api/ai/chat', {
            method: 'POST',
            body: JSON.stringify({ message: text, conversationId: chatConversationId })
        });
        loader.remove();
        chatConversationId = res.data.conversationId;
        appendChatMsg(box, res.data.reply, 'assistant');
    } catch (err) {
        loader.remove();
        appendChatMsg(box, 'Error: ' + err.message, 'assistant');
    }
}

function appendChatMsg(container, text, role) {
    const div = document.createElement('div');
    div.className = `chat-msg ${role}`;
    div.textContent = text;
    container.appendChild(div);
    container.scrollTop = container.scrollHeight;
}
