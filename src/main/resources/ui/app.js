const groupsEl = document.querySelector('#groups');
const countEl = document.querySelector('#count');
const input = document.querySelector('#taskInput');
const dateInput = document.querySelector('#taskDate');
const colors = ['CREAM', 'YELLOW', 'PINK', 'BLUE', 'GREEN', 'LAVENDER'];
const migrationKey = 'desktopStickyJsonMigrationComplete';
const legacyKey = 'desktopStickyTasks';
const defaultGroups = [{ date: '오늘', items: [
  { content: '프로젝트 UI 디자인 완성', completed: false },
  { content: '기능명세서 반영', completed: false },
  { content: '할 일 목록 기능 점검', completed: true }
]}];
let groups = [];
let color = 'YELLOW';
let initialized = false;

function normalizeGroups(source) {
  if (!Array.isArray(source)) return [];
  return source.map(group => ({
    date: !group.date || group.date === '오늘' ? localDateValue() : group.date,
    items: Array.isArray(group.items) ? group.items.map(entry => Array.isArray(entry)
      ? { content: String(entry[0] ?? ''), completed: Boolean(entry[1]), id: '' }
      : { ...entry, content: String(entry.content ?? ''), completed: Boolean(entry.completed), id: entry.id ?? '' }
    ).filter(item => item.content.trim()) : []
  }));
}

function setColor(nextColor) {
  color = colors.includes(nextColor) ? nextColor : 'YELLOW';
  const palette = {
    CREAM: ['#fff8dc', '#f4e8bd'], YELLOW: ['#fff1a8', '#ffdf82'],
    PINK: ['#ffd6e7', '#f7bad1'], BLUE: ['#d7efff', '#b9e0f8'],
    GREEN: ['#dff5d8', '#c6e8b9'], LAVENDER: ['#e7ddff', '#d2c2f2']
  };
  document.documentElement.style.setProperty('--note-color', palette[color][0]);
  document.documentElement.style.setProperty('--bar-color', palette[color][1]);
}

function localDateValue(date = new Date()) {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

function displayDate(value) {
  if (value === '오늘' || value === localDateValue()) return '오늘';
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value);
  return match ? `${Number(match[2])}월 ${Number(match[3])}일` : value;
}

function stateFromJava() {
  const raw = window.desktopApp?.loadState?.();
  return raw ? JSON.parse(raw) : null;
}

function persist() {
  const bridge = window.desktopApp;
  if (bridge?.saveState) {
    const saved = bridge.saveState(JSON.stringify({ color, groups }));
    if (saved) {
      const state = JSON.parse(saved);
      groups = normalizeGroups(state.groups);
      setColor(state.color);
    }
    localStorage.setItem(migrationKey, 'true');
  } else {
    localStorage.setItem(legacyKey, JSON.stringify(groups));
  }
}

function progress() {
  const total = groups.reduce((sum, group) => sum + group.items.length, 0);
  const done = groups.reduce((sum, group) => sum + group.items.filter(item => item.completed).length, 0);
  return total ? Math.round(done / total * 100) : 0;
}

function editTask(label, item) {
  const editor = document.createElement('input');
  editor.className = 'inline-edit';
  editor.maxLength = 80;
  editor.value = item.content;
  label.replaceWith(editor);
  editor.focus();
  editor.select();
  let finished = false;
  const finish = save => {
    if (finished) return;
    finished = true;
    const value = editor.value.trim();
    if (save && value) item.content = value;
    persist();
    render();
  };
  editor.addEventListener('keydown', event => {
    if (event.key === 'Enter') { event.preventDefault(); finish(true); }
    if (event.key === 'Escape') { event.preventDefault(); finish(false); }
  });
  editor.addEventListener('blur', () => finish(true));
}

function render() {
  groupsEl.replaceChildren();
  groups.forEach(group => {
    const section = document.createElement('section');
    section.className = 'group';
    const heading = document.createElement('h2');
    heading.textContent = displayDate(group.date);
    section.append(heading);
    group.items.forEach(item => {
      const row = document.createElement('div');
      row.className = `todo${item.completed ? ' done' : ''}`;
      const box = document.createElement('span');
      box.className = 'box';
      box.textContent = item.completed ? '✓' : '';
      const label = document.createElement('span');
      label.className = 'label';
      label.textContent = item.content;
      const remove = document.createElement('button');
      remove.className = 'remove';
      remove.type = 'button';
      remove.setAttribute('aria-label', `${item.content} 삭제`);
      remove.textContent = '×';
      row.append(box, label, remove);
      row.addEventListener('click', event => {
        if (event.target === remove || event.target.classList.contains('inline-edit')) return;
        item.completed = !item.completed;
        persist();
        render();
      });
      row.addEventListener('dblclick', event => {
        if (event.target === remove || event.target.classList.contains('inline-edit')) return;
        event.preventDefault();
        editTask(label, item);
      });
      remove.addEventListener('click', event => {
        event.stopPropagation();
        group.items = group.items.filter(candidate => candidate !== item);
        persist();
        render();
      });
      section.append(row);
    });
    groupsEl.append(section);
  });
  countEl.textContent = `전체 완료율 ${progress()}%`;
}

function addTask() {
  const content = input.value.trim();
  if (!content) { input.focus(); return; }
  const selectedDate = dateInput.value || localDateValue();
  let selectedGroup = groups.find(group => group.date === selectedDate);
  if (!selectedGroup) { selectedGroup = { date: selectedDate, items: [] }; groups.push(selectedGroup); }
  selectedGroup.items.push({ content, completed: false, id: '' });
  input.value = '';
  persist();
  render();
  input.focus();
}

function initialize() {
  if (initialized || !window.desktopApp?.loadState) return;
  initialized = true;
  const saved = stateFromJava() ?? {};
  const savedGroups = normalizeGroups(saved.groups);
  const hasSavedTasks = savedGroups.some(group => group.items.length > 0);
  const hasSavedState = saved.taskListInitialized === true || hasSavedTasks;
  let legacyGroups = null;
  if (localStorage.getItem(migrationKey) !== 'true') {
    try {
      const raw = localStorage.getItem(legacyKey);
      if (raw) legacyGroups = normalizeGroups(JSON.parse(raw));
    } catch { legacyGroups = null; }
  }
  groups = hasSavedState ? savedGroups
    : legacyGroups !== null ? legacyGroups
    : normalizeGroups(defaultGroups);
  setColor(saved.color);
  if (hasSavedState) {
    localStorage.setItem(migrationKey, 'true');
    render();
  } else persist();
}

document.querySelector('#addTask').addEventListener('click', addTask);
dateInput.value = localDateValue();
input.addEventListener('keydown', event => { if (event.key === 'Enter') addTask(); });
document.querySelector('#add').addEventListener('click', () => input.focus());
document.querySelector('#clearDone').addEventListener('click', () => {
  groups.forEach(group => { group.items = group.items.filter(item => !item.completed); });
  persist();
  render();
});
document.querySelector('#colorBtn').addEventListener('click', () => {
  const next = (colors.indexOf(color) + 1) % colors.length;
  setColor(colors[next]);
  persist();
});

window.addEventListener('desktopBridgeReady', () => {
  const bridge = window.desktopApp;
  document.querySelector('#closeBtn').onclick = () => bridge.close();
  document.querySelector('#minBtn').onclick = () => bridge.minimize();
  let dragging = false;
  document.querySelector('#dragbar').addEventListener('mousedown', event => {
    if (event.target.closest('.traffic') || event.target.closest('.bar-actions')) return;
    dragging = true;
    bridge.startDrag(event.screenX, event.screenY);
  });
  window.addEventListener('mousemove', event => {
    if (dragging) bridge.dragTo(event.screenX, event.screenY);
  });
  window.addEventListener('mouseup', () => { dragging = false; });
  initialize();
});
