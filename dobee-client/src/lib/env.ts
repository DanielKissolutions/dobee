import { z } from "zod";

const publicEnvSchema = z.object({
	NEXT_PUBLIC_API_BASE_URL: z
		.string()
		.url()
		.default("http://localhost:8080"),
	NEXT_PUBLIC_FEATURE_NEW_AWESOME: z
		.enum(["true", "false"]).default("false"),
});

const serverEnvSchema = z.object({
	NODE_ENV: z.enum(["development", "test", "production"]).default("development"),
	OUTBOUND_ALLOWLIST: z
		.string()
		.default("localhost,127.0.0.1"),
	REQUEST_TIMEOUT_MS: z
		.string()
		.regex(/^\d+$/)
		.default("10000"),
	AUTH_SECRET: z.string().min(1, "AUTH_SECRET is required"),
});

function parseCsv(value: string): string[] {
	return value
		.split(",")
		.map((v) => v.trim())
		.filter(Boolean);
}

const rawPublic = {
	NEXT_PUBLIC_API_BASE_URL: process.env.NEXT_PUBLIC_API_BASE_URL,
	NEXT_PUBLIC_FEATURE_NEW_AWESOME: process.env.NEXT_PUBLIC_FEATURE_NEW_AWESOME,
};

const rawServer = {
	NODE_ENV: process.env.NODE_ENV,
	OUTBOUND_ALLOWLIST: process.env.OUTBOUND_ALLOWLIST,
	REQUEST_TIMEOUT_MS: process.env.REQUEST_TIMEOUT_MS,
	AUTH_SECRET: process.env.AUTH_SECRET,
};

export const publicEnv = publicEnvSchema.parse(rawPublic);
const serverEnvParsed = serverEnvSchema.parse(rawServer);

export const serverEnv = {
	...serverEnvParsed,
	OUTBOUND_ALLOWLIST: parseCsv(serverEnvParsed.OUTBOUND_ALLOWLIST),
	REQUEST_TIMEOUT_MS: Number(serverEnvParsed.REQUEST_TIMEOUT_MS),
} as const;
