import { Todo, TodoCreate, TodoSchema, TodosResponseSchema } from "@/lib/todos/types";

const todos: Todo[] = [];
const idempotency = new Map<string, Todo>();

export async function listTodos(): Promise<ReturnType<typeof TodosResponseSchema.parse>> {
	return TodosResponseSchema.parse({ items: todos });
}

export async function createTodo(input: TodoCreate, opts?: { idempotencyKey?: string }): Promise<Todo> {
	if (opts?.idempotencyKey && idempotency.has(opts.idempotencyKey)) {
		return TodoSchema.parse(idempotency.get(opts.idempotencyKey));
	}
	const now = new Date().toISOString();
	const todo: Todo = { id: crypto.randomUUID(), title: input.title, completed: false, createdAt: now };
	todos.push(todo);
	if (opts?.idempotencyKey) idempotency.set(opts.idempotencyKey, todo);
	return TodoSchema.parse(todo);
}
