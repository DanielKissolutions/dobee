import { serverEnv } from "@/lib/env";
import { randomUUID } from "crypto";

const MAX_RESPONSE_BYTES = 5 * 1024 * 1024; // 5MB

function assertAllowedUrl(url: URL): void {
	const hostname = url.hostname.toLowerCase();
	const isAllowed = serverEnv.OUTBOUND_ALLOWLIST.some((allowed) => {
		const allowedHost = allowed.toLowerCase();
		return hostname === allowedHost || hostname.endsWith(`.${allowedHost}`);
	});
	if (!isAllowed) {
		throw new Error(`Blocked outbound request to disallowed host: ${hostname}`);
	}
}

export type SafeFetchInit = Omit<RequestInit, "body"> & {
	body?: string | Buffer | Uint8Array;
	idempotencyKey?: string;
	correlationId?: string;
	timeoutMs?: number;
};

export async function safeFetch(input: string | URL, init: SafeFetchInit = {}): Promise<Response> {
	const url = new URL(input.toString());
	assertAllowedUrl(url);

	const controller = new AbortController();
	const timeout = setTimeout(() => controller.abort(), init.timeoutMs ?? serverEnv.REQUEST_TIMEOUT_MS);

	const correlationId = init.correlationId ?? randomUUID();
	const headers = new Headers(init.headers);
	headers.set("x-correlation-id", correlationId);
	if (init.idempotencyKey) headers.set("idempotency-key", init.idempotencyKey);

	try {
		const response = await fetch(url, {
			...init,
			headers,
			signal: controller.signal,
		});

		const reader = response.body?.getReader();
		if (reader) {
			let total = 0;
			while (true) {
				const { done, value } = await reader.read();
				if (done) break;
				total += value.byteLength;
				if (total > MAX_RESPONSE_BYTES) {
					controller.abort();
					throw new Error("Response too large");
				}
			}
		}

		return response;
	} finally {
		clearTimeout(timeout);
	}
}
