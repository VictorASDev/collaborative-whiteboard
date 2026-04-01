import { apiDeleteIdea, apiGetIdeas, apiUpdateIdea } from './api.js';
import { clamp, el } from './utils.js';

let boardEl;
let statusEl;
const notePositions = new Map();

export function initBoard({ board, status }) {
  boardEl = board;
  statusEl = status;
}

export function setStatus(message) {
  statusEl.textContent = message ?? '';
}

function randomPosition() {
  const rect = boardEl.getBoundingClientRect();
  const pad = 16;
  const x = Math.floor(pad + Math.random() * Math.max(0, rect.width - 260));
  const y = Math.floor(pad + Math.random() * Math.max(0, rect.height - 220));
  return { x, y };
}

function renderEmpty() {
  boardEl.innerHTML = '';
  boardEl.appendChild(el('div', { class: 'empty' }, 'No ideas yet. Create the first post-it.'));
}

function enableDrag(noteEl) {
  let dragging = false;
  let startX = 0;
  let startY = 0;
  let originX = 0;
  let originY = 0;

  const onPointerDown = (e) => {
    if (e.button !== 0) return;
    if (e.target.closest('button')) return;
    dragging = true;
    noteEl.setPointerCapture(e.pointerId);

    const rect = noteEl.getBoundingClientRect();
    startX = e.clientX;
    startY = e.clientY;
    originX = rect.left - boardEl.getBoundingClientRect().left;
    originY = rect.top - boardEl.getBoundingClientRect().top;
    noteEl.classList.add('note--dragging');
  };

  const onPointerMove = (e) => {
    if (!dragging) return;
    const dx = e.clientX - startX;
    const dy = e.clientY - startY;

    const boardRect = boardEl.getBoundingClientRect();
    const x = clamp(originX + dx, 0, Math.max(0, boardRect.width - noteEl.offsetWidth));
    const y = clamp(originY + dy, 0, Math.max(0, boardRect.height - noteEl.offsetHeight));

    noteEl.style.left = `${x}px`;
    noteEl.style.top = `${y}px`;
    notePositions.set(noteEl.dataset.id, { x, y });
  };

  const onPointerUp = () => {
    if (!dragging) return;
    dragging = false;
    noteEl.classList.remove('note--dragging');
  };

  noteEl.addEventListener('pointerdown', onPointerDown);
  noteEl.addEventListener('pointermove', onPointerMove);
  noteEl.addEventListener('pointerup', onPointerUp);
  noteEl.addEventListener('pointercancel', onPointerUp);
}

async function onDelete(idea) {
  try {
    setStatus('Deleting…');
    await apiDeleteIdea(idea.id);
    await refresh();
    setStatus('Deleted.');
  } catch (e) {
    setStatus(e.message);
  }
}

async function onEdit(idea) {
  const newContent = window.prompt('New content:', idea.content);
  if (newContent == null) return;

  const newAuthor = window.prompt('New author:', idea.author);
  if (newAuthor == null) return;

  try {
    setStatus('Updating…');
    await apiUpdateIdea(idea.id, { content: newContent.trim(), author: newAuthor.trim() });
    await refresh();
    setStatus('Updated.');
  } catch (e) {
    setStatus(e.message);
  }
}

function makeNote(idea) {
  const id = idea.id;
  const pos = notePositions.get(id) ?? randomPosition();
  notePositions.set(id, pos);

  const note = el(
    'div',
    { class: 'note', dataset: { id } },
    el('div', { class: 'note__content' }, idea.content),
    el(
      'div',
      { class: 'note__meta' },
      el('span', { class: 'note__author' }, `@${idea.author}`),
      el('span', { class: 'note__likes' }, `♥ ${idea.likes}`)
    ),
    el(
      'div',
      { class: 'note__actions' },
      el('button', { class: 'btn btn--tiny', onClick: () => onEdit(idea) }, 'Edit'),
      el('button', { class: 'btn btn--tiny btn--danger', onClick: () => onDelete(idea) }, 'Delete')
    )
  );

  note.style.left = `${pos.x}px`;
  note.style.top = `${pos.y}px`;

  enableDrag(note);
  return note;
}

function renderIdeas(ideas) {
  boardEl.innerHTML = '';
  if (!ideas?.length) {
    renderEmpty();
    return;
  }
  for (const idea of ideas) {
    boardEl.appendChild(makeNote(idea));
  }
}

export async function refresh() {
  const ideas = await apiGetIdeas();
  renderIdeas(ideas);
}
