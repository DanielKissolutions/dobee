export type Problem = {
	type: string;
	title: string;
	status: number;
	detail?: string;
	instance?: string;
	errors?: Record<string, unknown>;
};

export function problemJson(problem: Problem): Response {
	return new Response(JSON.stringify(problem), {
		status: problem.status,
		headers: {
			"content-type": "application/problem+json",
		},
	});
}

export class HttpError extends Error {
	status: number;
	problem: Problem;

	constructor(problem: Problem) {
		super(problem.title);
		this.status = problem.status;
		this.problem = problem;
	}
}

export function badRequest(detail: string, errors?: Record<string, unknown>): HttpError {
	return new HttpError({
		type: "about:blank",
		title: "Bad Request",
		status: 400,
		detail,
		errors,
	});
}

export function unauthorized(detail = "Unauthorized"): HttpError {
	return new HttpError({
		type: "about:blank",
		title: "Unauthorized",
		status: 401,
		detail,
	});
}

export function tooManyRequests(detail = "Too Many Requests"): HttpError {
	return new HttpError({
		type: "about:blank",
		title: "Too Many Requests",
		status: 429,
		detail,
	});
}

export function internalServerError(detail = "Internal Server Error"): HttpError {
	return new HttpError({
		type: "about:blank",
		title: "Internal Server Error",
		status: 500,
		detail,
	});
}
