import { NextRequest, NextResponse } from "next/server";
import { auth } from "./auth";
import { Problem } from "@/lib/problem";

// In-memory token bucket (per instance). For production, use a shared store.
const RATE_LIMIT_CAPACITY = 60;
const RATE_LIMIT_REFILL_MS = 60_000;
const buckets = new Map<string, { tokens: number; updatedAt: number }>();

function takeToken(key: string): boolean {
	const now = Date.now();
	const bucket = buckets.get(key) ?? { tokens: RATE_LIMIT_CAPACITY, updatedAt: now };
	// Refill
	const elapsed = now - bucket.updatedAt;
	if (elapsed > 0) {
		const refill = Math.floor(elapsed / RATE_LIMIT_REFILL_MS) * RATE_LIMIT_CAPACITY;
		bucket.tokens = Math.min(RATE_LIMIT_CAPACITY, bucket.tokens + refill);
		bucket.updatedAt = now;
	}
	if (bucket.tokens <= 0) {
		buckets.set(key, bucket);
		return false;
	}
	bucket.tokens -= 1;
	buckets.set(key, bucket);
	return true;
}

export default async function middleware(req: NextRequest) {
	const correlationId =
		req.headers.get("x-correlation-id") ?? (globalThis.crypto?.randomUUID?.() ?? `${Date.now()}-${Math.random()}`);

	// Rate limit by ip + path
	const ip = (req as any).ip ?? req.headers.get("x-forwarded-for") ?? "unknown";
	const key = `${ip}:${new URL(req.url).pathname}`;
	if (!takeToken(key)) {
		const problem: Problem = {
			type: "about:blank",
			title: "Too Many Requests",
			status: 429,
			detail: "Rate limit exceeded",
		};
		return new NextResponse(JSON.stringify(problem), {
			status: 429,
			headers: {
				"content-type": "application/problem+json",
				"x-correlation-id": correlationId,
			},
		});
	}

	// AuthZ: protect (app) routes and non-GET mutations under /api/v1/todos
	const { pathname } = new URL(req.url);
	const isProtectedApp = pathname.startsWith("/todos") || pathname.startsWith("/(app)");
	const isProtectedApiMutation = pathname.startsWith("/api/v1/todos") && req.method !== "GET";

	if (isProtectedApp || isProtectedApiMutation) {
		const session = await auth();
		if (!session) {
			if (pathname.startsWith("/api")) {
				const problem: Problem = {
					type: "about:blank",
					title: "Unauthorized",
					status: 401,
					detail: "Authentication required",
				};
				return new NextResponse(JSON.stringify(problem), {
					status: 401,
					headers: {
						"content-type": "application/problem+json",
						"x-correlation-id": correlationId,
					},
				});
			}
			const url = new URL("/login", req.url);
			const res = NextResponse.redirect(url);
			res.headers.set("x-correlation-id", correlationId);
			return res;
		}
	}

	const res = NextResponse.next();
	res.headers.set("x-correlation-id", correlationId);
	return res;
}

export const config = {
	matcher: ["/api/:path*", "/(app)/:path*", "/todos"],
};
