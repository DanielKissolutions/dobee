import type { NextConfig } from "next";

const securityHeaders = [
	{ key: "X-Frame-Options", value: "DENY" },
	{ key: "X-Content-Type-Options", value: "nosniff" },
	{ key: "Referrer-Policy", value: "no-referrer" },
	{ key: "Strict-Transport-Security", value: "max-age=63072000; includeSubDomains; preload" },
];

const nextConfig: NextConfig = {
	env: {
		// Publicly exposed vars must be prefixed with NEXT_PUBLIC_
		NEXT_PUBLIC_API_BASE_URL: process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080",
		NEXT_PUBLIC_FEATURE_NEW_AWESOME: process.env.NEXT_PUBLIC_FEATURE_NEW_AWESOME || "false",
	},
	experimental: {
		// Ensure turbopack uses env replacements consistently across profiles
		esmExternals: true,
	},
	async headers() {
		return [
			{
				source: "/(.*)",
				headers: securityHeaders,
			},
		];
	},
};

export default nextConfig;
