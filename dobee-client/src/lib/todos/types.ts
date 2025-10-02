import { z } from "zod";

export const TodoSchema = z.object({
	id: z.string().uuid(),
	title: z.string().min(1).max(200),
	completed: z.boolean(),
	createdAt: z.string(),
});

export const TodoCreateSchema = z.object({
	title: z.string().min(1).max(200),
});

export const TodosResponseSchema = z.object({
	items: z.array(TodoSchema),
});

export type Todo = z.infer<typeof TodoSchema>;
export type TodoCreate = z.infer<typeof TodoCreateSchema>;
