import { apiCreateIdea } from './api.js';
import { initBoard, refresh, setStatus } from './board.js';
import { connectWebSocket } from './websocket.js';

const form = document.getElementById('create-form');
const contentInput = document.getElementById('idea-content');
const authorInput = document.getElementById('idea-author');
const board = document.getElementById('board');
const statusEl = document.getElementById('status');

initBoard({ board, status: statusEl });

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const content = contentInput.value.trim();
  const author = authorInput.value.trim();
  if (!content || !author) {
    setStatus('Fill content + author.');
    return;
  }

  try {
    setStatus('Creating…');
    await apiCreateIdea({ content, author });
    contentInput.value = '';
    await refresh();
    setStatus('Created.');
  } catch (err) {
    setStatus(err.message);
  }
});

window.addEventListener('load', async () => {
  try {
    connectWebSocket(refresh);
    setStatus('Loading…');
    await refresh();
    setStatus('');
  } catch (e) {
    setStatus(e.message);
  }
});
