import { listTodos } from "@/lib/todos/service";
import { createTodo } from "@/lib/todos/service";
import { revalidatePath } from "next/cache";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth/config";
import { redirect } from "next/navigation";

export default async function TodosPage() {
	const session = await getServerSession(authOptions);
	if (!session) redirect("/login");
	const data = await listTodos();

	async function create(formData: FormData) {
		"use server";
		const title = String(formData.get("title") ?? "").trim();
		if (!title) return;
		await createTodo({ title });
		revalidatePath("/todos");
	}

	return (
		<div className="max-w-lg mx-auto p-6 space-y-4">
			<h1 className="text-2xl font-semibold">Todos</h1>
			<form action={create} className="flex gap-2">
				<input name="title" placeholder="New todo title" className="border rounded px-3 py-2 flex-1" />
				<button type="submit" className="bg-black text-white px-4 py-2 rounded">Add</button>
			</form>
			<ul className="space-y-2">
				{data.items.map((t) => (
					<li key={t.id} className="border rounded px-3 py-2 flex items-center justify-between">
						<span>{t.title}</span>
						{t.completed ? <span className="text-green-700">Done</span> : <span className="text-gray-500">Open</span>}
					</li>
				))}
			</ul>
		</div>
	);
}
