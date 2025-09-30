document.addEventListener('DOMContentLoaded', () => {
    const chat = document.getElementById('chat-messages');
    const input = document.getElementById('user-input');
    const button = document.getElementById('send-button');
    let isProcessing = false;

    // Auto-resize textarea
    function resizeInput() {
        input.style.height = 'auto';
        input.style.height = Math.min(input.scrollHeight, 200) + 'px';
    }

    function addMessage(text, isUser = false) {
        const msg = document.createElement('div');
        msg.className = `message ${isUser ? 'user-message' : 'ai-message'}`;
        msg.textContent = text;
        chat.appendChild(msg);
        chat.scrollTop = chat.scrollHeight;
        return msg;
    }

    function setLoading(loading) {
        isProcessing = loading;
        button.disabled = loading;
        button.style.opacity = loading ? 0.6 : 1;
    }

    async function sendMessage() {
        const message = input.value.trim();
        if (!message || isProcessing) return;

        // Add user message and clear input
        addMessage(message, true);
        input.value = '';
        input.style.height = 'auto';
        setLoading(true);

        try {
            const loadingMsg = addMessage('...');
            let responseText = '';

            const res = await fetch(`/ask-stream?question=${encodeURIComponent(message)}`);
            if (!res.ok) throw new Error(`Error: ${res.status}`);

            const reader = res.body.getReader();
            const decoder = new TextDecoder();
            
            while (true) {
                const { done, value } = await reader.read();
                if (done) break;
                
                responseText += decoder.decode(value, { stream: true });
                loadingMsg.textContent = responseText || '...';
                chat.scrollTop = chat.scrollHeight;
            }

            if (!responseText) {
                loadingMsg.textContent = 'No response received';
            }
        } catch (err) {
            console.error('Error:', err);
            addMessage(`Error: ${err.message}`);
        } finally {
            setLoading(false);
        }
    }

    // Event listeners
    input.addEventListener('input', resizeInput);
    input.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    });
    button.addEventListener('click', sendMessage);
    
    // Initial resize
    resizeInput();
});
