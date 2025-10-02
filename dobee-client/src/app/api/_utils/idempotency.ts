export function getIdempotencyKey(headers: Headers): string | undefined {
	const key = headers.get("idempotency-key") ?? headers.get("Idempotency-Key");
	return key ?? undefined;
}
