import { Problem } from "@/lib/problem";

export function methodNotAllowed(allowed: string[]): Response {
	const problem: Problem = {
		type: "about:blank",
		title: "Method Not Allowed",
		status: 405,
		detail: `Allowed: ${allowed.join(", ")}`,
	};
	return new Response(JSON.stringify(problem), {
		status: 405,
		headers: { "content-type": "application/problem+json", "allow": allowed.join(", ") },
	});
}
