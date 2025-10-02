import { z } from "zod";
import { NextRequest } from "next/server";
import { problemJson, badRequest, internalServerError, unauthorized } from "@/lib/problem";
import { listTodos, createTodo } from "@/lib/todos/service";
import { TodoSchema, TodoCreateSchema, TodosResponseSchema } from "@/lib/todos/types";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth/config";

export async function GET() {
	const data = await listTodos();
	return new Response(JSON.stringify(TodosResponseSchema.parse(data)), {
		headers: { "content-type": "application/json" },
	});
}

export async function POST(req: NextRequest) {
	try {
		const session = await getServerSession(authOptions);
		if (!session) throw unauthorized();
		const key = req.headers.get("idempotency-key") ?? undefined;
		const json = await req.json().catch(() => null);
		const parsed = TodoCreateSchema.safeParse(json);
		if (!parsed.success) {
			throw badRequest("Invalid request body", { issues: parsed.error.flatten() });
		}
		const created = await createTodo(parsed.data, { idempotencyKey: key });

		// Minimal audit log
		const correlationId = req.headers.get("x-correlation-id") ?? "unknown";
		console.info("audit.todo.create", {
			userId: (session.user as any).id,
			correlationId,
			todoId: created.id,
		});

		return new Response(JSON.stringify(TodoSchema.parse(created)), {
			status: 201,
			headers: { "content-type": "application/json" },
		});
	} catch (err) {
		if (err && typeof err === "object" && "status" in (err as any)) {
			return problemJson((err as any).problem);
		}
		return problemJson(internalServerError("Unexpected error").problem);
	}
}
