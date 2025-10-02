type CacheMode = RequestCache | "force-cache" | "no-store";

export async function fetchJson<T>(input: RequestInfo | URL, init?: RequestInit & { next?: { revalidate?: number; tags?: string[] } }): Promise<T> {
	const res = await fetch(input, {
		...init,
		headers: { "accept": "application/json", ...(init?.headers ?? {}) },
		next: init?.next,
	});
	if (!res.ok) throw new Error(`Request failed: ${res.status}`);
	return res.json() as Promise<T>;
}
