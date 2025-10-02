"use client";
import { signIn } from "next-auth/react";

export default function LoginPage() {
	async function onSubmit(formData: FormData) {
		const email = String(formData.get("email") ?? "");
		const password = String(formData.get("password") ?? "");
		await signIn("credentials", { email, password, callbackUrl: "/todos" });
	}
	return (
		<div className="max-w-sm mx-auto p-6 space-y-4">
			<h1 className="text-2xl font-semibold">Login</h1>
			<form action={onSubmit} className="space-y-3">
				<input name="email" type="email" placeholder="Email" className="border rounded px-3 py-2 w-full" />
				<input name="password" type="password" placeholder="Password" className="border rounded px-3 py-2 w-full" />
				<button className="bg-black text-white px-4 py-2 rounded w-full">Sign in</button>
			</form>
		</div>
	);
}
