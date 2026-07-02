import { StoreBrowser } from "@/components/store-browser";

export default async function StoreCategoryPage({ params }: { params: Promise<{ category: string }> }) {
  const { category } = await params;
  return (
    <div className="mx-auto max-w-7xl px-6 py-12">
      <p className="text-sm font-bold uppercase tracking-[0.35em] text-sky-300">Category</p>
      <h1 className="mt-4 text-4xl font-black capitalize text-white">{category.replaceAll("-", " ")}</h1>
      <div className="mt-8">
        <StoreBrowser category={category} />
      </div>
    </div>
  );
}
