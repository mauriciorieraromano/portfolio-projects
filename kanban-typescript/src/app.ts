type Column = 'todo' | 'doing' | 'done';
interface Card {
  id: string;
  title: string;
  column: Column;
}

const COLUMNS: Record<Column, string> = { todo: 'To do', doing: 'Doing', done: 'Done' };
const STORAGE_KEY = 'kanban-cards';

function load(): Card[] {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]') as Card[];
  } catch {
    return [];
  }
}

let cards: Card[] = load();

function save(next: Card[]): void {
  cards = next;
  localStorage.setItem(STORAGE_KEY, JSON.stringify(cards));
  render();
}

function move(id: string, column: Column): void {
  save(cards.map((card) => (card.id === id ? { ...card, column } : card)));
}

function renderCard(card: Card): HTMLElement {
  const item = document.createElement('li');
  item.draggable = true;
  item.addEventListener('dragstart', (event) => event.dataTransfer?.setData('text/plain', card.id));

  const title = document.createElement('span');
  title.textContent = card.title;

  const select = document.createElement('select');
  select.setAttribute('aria-label', `Move ${card.title}`);
  for (const [value, label] of Object.entries(COLUMNS)) {
    select.add(new Option(label, value, false, value === card.column));
  }
  select.addEventListener('change', () => move(card.id, select.value as Column));

  const remove = document.createElement('button');
  remove.textContent = '×';
  remove.setAttribute('aria-label', `Delete ${card.title}`);
  remove.addEventListener('click', () => save(cards.filter((c) => c.id !== card.id)));

  item.append(title, select, remove);
  return item;
}

function render(): void {
  const board = document.querySelector<HTMLElement>('#board')!;
  board.replaceChildren(
    ...(Object.keys(COLUMNS) as Column[]).map((column) => {
      const section = document.createElement('section');
      section.dataset.column = column;
      const heading = document.createElement('h2');
      const inColumn = cards.filter((card) => card.column === column);
      heading.textContent = `${COLUMNS[column]} (${inColumn.length})`;
      const list = document.createElement('ul');
      list.append(...inColumn.map(renderCard));
      section.addEventListener('dragover', (event) => event.preventDefault());
      section.addEventListener('drop', (event) => {
        event.preventDefault();
        move(event.dataTransfer?.getData('text/plain') ?? '', column);
      });
      section.append(heading, list);
      return section;
    }),
  );
}

document.querySelector<HTMLFormElement>('#new-card')!.addEventListener('submit', (event) => {
  event.preventDefault();
  const input = document.querySelector<HTMLInputElement>('#title')!;
  const title = input.value.trim();
  if (!title) return;
  save([...cards, { id: Date.now().toString(36) + Math.random().toString(36).slice(2), title, column: 'todo' }]);
  input.value = '';
});

render();
