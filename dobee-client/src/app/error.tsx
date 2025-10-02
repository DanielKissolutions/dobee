"use client";

export default function GlobalError({ error }: { error: Error & { digest?: string } }) {
	return (
		<html>
			<body>
				<div className="max-w-lg mx-auto p-6 space-y-3">
					<h1 className="text-xl font-semibold">Something went wrong</h1>
					<p>We're sorry. Please try again, or go back to the previous page.</p>
					{process.env.NODE_ENV !== "production" && error?.digest && (
						<p className="text-xs text-gray-500">Ref: {error.digest}</p>
					)}
				</div>
			</body>
		</html>
	);
}
