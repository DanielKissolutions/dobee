import type { NextAuthOptions } from "next-auth";
import Credentials from "next-auth/providers/credentials";

export type AppUser = {
	id: string;
	roles: string[];
};

export const authOptions: NextAuthOptions = {
	session: {
		strategy: "jwt",
		maxAge: 60 * 60, // 1 hour
	},
	cookies: {
		sessionToken: {
			name: process.env.NODE_ENV === "production" ? "__Secure-next-auth.session-token" : "next-auth.session-token",
			options: {
				httpOnly: true,
				secure: process.env.NODE_ENV === "production",
				sameSite: "lax",
				path: "/",
			},
		},
	},
	providers: [
		Credentials({
			name: "Credentials",
			credentials: {
				email: { label: "Email", type: "email" },
				password: { label: "Password", type: "password" },
			},
			async authorize(credentials) {
				const email = String(credentials?.email ?? "").trim().toLowerCase();
				const password = String(credentials?.password ?? "");
				// Demo-only: accept any non-empty password, assign basic role
				if (!email || !password) return null;
				const user: AppUser & { email: string } = { id: email, roles: ["user"], email };
				return user;
			},
		})
	],
	callbacks: {
		async jwt({ token, user }) {
			if (user) {
				token.sub = (user as any).id;
				(token as any).roles = (user as any).roles ?? [];
			}
			return token;
		},
		async session({ session, token }) {
			(session.user as any) = { id: token.sub!, roles: (token as any).roles ?? [] } as AppUser;
			return session;
		},
	},
	pages: {
		signIn: "/login",
	},
};
