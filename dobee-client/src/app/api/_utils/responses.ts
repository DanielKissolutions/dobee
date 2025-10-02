import { Problem, problemJson } from "@/lib/problem";

export function json(data: unknown, init?: ResponseInit): Response {
	return new Response(JSON.stringify(data), {
		status: init?.status ?? 200,
		headers: { "content-type": "application/json", ...(init?.headers ?? {}) },
	});
}

export function problem(problem: Problem) {
	return problemJson(problem);
}
